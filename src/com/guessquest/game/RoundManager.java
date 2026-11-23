package com.guessquest.game;

import com.guessquest.common.*;
import com.guessquest.server.GameServer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

/**
 * Authoritative round lifecycle and timer controller.
 * Manages WAITING -> RUNNING -> ENDED state transitions.
 * Pure polymorphism: Interacts only with the GameMode interface, containing zero mode-specific if/else checks.
 */
public class RoundManager {

    public enum RoundState {
        WAITING,
        RUNNING,
        ENDED
    }

    private final GameServer server;
    private final WordRepository wordRepository;
    private final ScheduledExecutorService timerExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "Thread-RoundTimer");
        t.setDaemon(true);
        return t;
    });

    private GameMode currentMode;
    private GameSettings settings;
    private RoundState state = RoundState.WAITING;
    private int currentRoundNumber = 0;
    private int secondsRemaining = 0;
    private long roundStartMillis = 0;
    private ScheduledFuture<?> timerTask;

    private final List<PlayerInfo> roundSolvers = Collections.synchronizedList(new ArrayList<>());

    public RoundManager(GameServer server, WordRepository wordRepository) {
        this.server = server;
        this.wordRepository = wordRepository;
    }

    /**
     * Initializes match settings and selects the game mode strategy polymorphically.
     */
    public synchronized void startMatch(GameSettings settings) {
        this.settings = settings;
        this.currentRoundNumber = 0;

        // Factory selection of GameMode strategy
        if (settings.getMode() == GameSettings.ModeType.WORD) {
            this.currentMode = new WordMode(wordRepository);
        } else {
            this.currentMode = new NumberMode();
        }

        System.out.println("[RoundManager] Match started. Mode: " + currentMode.getModeName() +
                ", Rounds: " + settings.getTotalRounds() + ", Duration: " + settings.getRoundDurationSeconds() + "s");

        startNextRound();
    }

    /**
     * Begins the next round in the session.
     */
    public synchronized void startNextRound() {
        if (currentRoundNumber >= settings.getTotalRounds()) {
            System.out.println("[RoundManager] All " + settings.getTotalRounds() + " rounds finished.");
            state = RoundState.WAITING;
            server.getLobby().setGameInProgress(false);
            server.broadcastLobbyUpdate();
            return;
        }

        currentRoundNumber++;
        roundSolvers.clear();
        server.getLobby().resetPlayerRoundStates();

        // 1. Polymorphic round start
        currentMode.startRound(currentRoundNumber, settings);
        this.secondsRemaining = settings.getRoundDurationSeconds();
        this.roundStartMillis = System.currentTimeMillis();
        this.state = RoundState.RUNNING;

        // 2. Broadcast public clue (does NOT contain secret answer)
        RoundClue clue = currentMode.getPublicClue();
        server.broadcast(new Message(MessageType.ROUND_START, "SERVER", clue));
        System.out.println("[RoundManager] Broadcasted ROUND_START for round " + currentRoundNumber);

        // 3. Start 1-second interval timer
        if (timerTask != null && !timerTask.isDone()) {
            timerTask.cancel(true);
        }

        timerTask = timerExecutor.scheduleAtFixedRate(this::tickSecond, 1, 1, TimeUnit.SECONDS);
    }

    private void tickSecond() {
        synchronized (this) {
            if (state != RoundState.RUNNING) {
                return;
            }

            secondsRemaining--;
            double elapsed = (System.currentTimeMillis() - roundStartMillis) / 1000.0;

            // Check if strategy can offer a progressive clue hint
            if (currentMode.canProvideProgressiveHint(elapsed)) {
                String hint = currentMode.getProgressiveHint(elapsed);
                if (hint != null && !hint.isEmpty()) {
                    server.broadcast(new Message(MessageType.ROUND_HINT, "SERVER", hint));
                    System.out.println("[RoundManager] Hint broadcast: " + hint);
                }
            }

            // Broadcast tick
            server.broadcast(new Message(MessageType.ROUND_TICK, "SERVER", secondsRemaining));

            // Check time expiration
            if (secondsRemaining <= 0) {
                endRound("Time Expired!");
            }
        }
    }

    /**
     * Authoritative guess handler. Thread-safe evaluation against active GameMode.
     */
    public synchronized void submitGuess(String playerId, String guessText) {
        if (state != RoundState.RUNNING) {
            server.sendToPlayer(playerId, new Message(MessageType.GUESS_FEEDBACK, "SERVER",
                    new GuessFeedback(guessText, false, "Round is not currently active.", 0.0, 0)));
            return;
        }

        double elapsedSeconds = (System.currentTimeMillis() - roundStartMillis) / 1000.0;
        int currentSolversCount = roundSolvers.size();

        // Polymorphic evaluation - zero mode if/else checks
        GuessFeedback feedback = currentMode.evaluateGuess(playerId, guessText, elapsedSeconds, currentSolversCount);

        // Send private feedback back to guesser
        server.sendToPlayer(playerId, new Message(MessageType.GUESS_FEEDBACK, "SERVER", feedback));

        if (feedback.isCorrect()) {
            PlayerInfo player = server.getLobby().getPlayer(playerId);
            if (player != null && !player.isSolved()) {
                player.setSolved(true);
                player.setSolveRank(feedback.getSolveRank());
                player.setSolveTimeSeconds(feedback.getElapsedSeconds());
                roundSolvers.add(player);

                // Broadcast public announcement that this player solved it
                server.broadcast(new Message(MessageType.PLAYER_SOLVED, "SERVER", player));
                System.out.println("[RoundManager] Player '" + player.getUsername() + "' solved round " + currentRoundNumber +
                        " (Rank #" + feedback.getSolveRank() + ", " + String.format("%.1f", elapsedSeconds) + "s)");

                // Check if ALL active players have solved the puzzle
                int totalPlayers = server.getLobby().getPlayerCount();
                if (roundSolvers.size() >= totalPlayers) {
                    endRound("All players have solved the puzzle!");
                }
            }
        }
    }

    /**
     * Concludes the round, reveals the secret answer, and schedules the next round.
     */
    public synchronized void endRound(String reason) {
        if (state == RoundState.ENDED) {
            return;
        }

        state = RoundState.ENDED;
        if (timerTask != null) {
            timerTask.cancel(false);
        }

        // Secret answer is revealed polymorphically ONLY at round conclusion
        String secretAnswer = currentMode.getSecretAnswer();
        boolean hasNextRound = (currentRoundNumber < settings.getTotalRounds());

        if (!hasNextRound) {
            server.getLobby().setGameInProgress(false);
        }

        RoundEndInfo endInfo = new RoundEndInfo(
                currentRoundNumber,
                secretAnswer,
                reason,
                new ArrayList<>(roundSolvers),
                hasNextRound
        );

        server.broadcast(new Message(MessageType.ROUND_END, "SERVER", endInfo));
        System.out.println("[RoundManager] Round " + currentRoundNumber + " ended (" + reason + "). Revealed answer: " + secretAnswer);

        // 5-second countdown to next round or lobby return
        timerExecutor.schedule(() -> {
            synchronized (this) {
                if (hasNextRound) {
                    startNextRound();
                } else {
                    System.out.println("[RoundManager] Tournament match concluded.");
                    state = RoundState.WAITING;
                    server.getLobby().setGameInProgress(false);
                    server.broadcastLobbyUpdate();
                }
            }
        }, 5, TimeUnit.SECONDS);
    }

    public synchronized RoundState getState() {
        return state;
    }

    public synchronized int getSecondsRemaining() {
        return secondsRemaining;
    }

    public synchronized String getSecretAnswer() {
        return currentMode != null ? currentMode.getSecretAnswer() : "";
    }

    public void shutdown() {
        if (timerTask != null) {
            timerTask.cancel(true);
        }
        timerExecutor.shutdownNow();
    }
}
