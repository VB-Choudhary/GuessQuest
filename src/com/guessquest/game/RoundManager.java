package com.guessquest.game;

import com.guessquest.common.*;
import com.guessquest.persistence.HistoryStore;
import com.guessquest.server.GameServer;
import com.guessquest.util.AppLogger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

/**
 * Authoritative round lifecycle, scoring, and timer controller.
 * Polymorphically coordinates the active GameMode strategy and manages the Leaderboard.
 */
public class RoundManager {

    public enum RoundState {
        WAITING,
        RUNNING,
        ENDED
    }

    private final GameServer server;
    private final WordRepository wordRepository;
    private final Leaderboard leaderboard = new Leaderboard();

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
     * Initializes match settings, registers all lobby players, and starts the first round.
     */
    public synchronized void startMatch(GameSettings settings) {
        this.settings = settings;
        this.currentRoundNumber = 0;
        this.leaderboard.resetAllScores();

        // Register all currently gathered lobby players into leaderboard
        for (PlayerInfo p : server.getLobby().getPlayerList()) {
            this.leaderboard.registerPlayer(p.getUsername());
        }

        // Polymorphic strategy selection
        if (settings.getMode() == GameSettings.ModeType.WORD) {
            this.currentMode = new WordMode(wordRepository);
        } else {
            this.currentMode = new NumberMode();
        }

        AppLogger.info("Starting match: Mode=" + currentMode.getModeName() +
                ", Rounds=" + settings.getTotalRounds() + ", Duration=" + settings.getRoundDurationSeconds() + "s");

        startNextRound();
    }

    /**
     * Begins the next round in the session.
     */
    public synchronized void startNextRound() {
        if (currentRoundNumber >= settings.getTotalRounds()) {
            concludeMatch();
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
        AppLogger.info("Round " + currentRoundNumber + " started. Public clue broadcasted.");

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

            // Strategy progressive hint
            if (currentMode.canProvideProgressiveHint(elapsed)) {
                String hint = currentMode.getProgressiveHint(elapsed);
                if (hint != null && !hint.isEmpty()) {
                    server.broadcast(new Message(MessageType.ROUND_HINT, "SERVER", hint));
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

                // Record points in Leaderboard
                leaderboard.recordRoundScore(player.getUsername(), feedback.getSolveRank(),
                        feedback.getElapsedSeconds(), settings.getRoundDurationSeconds());

                // Broadcast public announcement that this player solved it
                server.broadcast(new Message(MessageType.PLAYER_SOLVED, "SERVER", player));
                AppLogger.info("Player '" + player.getUsername() + "' solved round " + currentRoundNumber +
                        " (Rank #" + feedback.getSolveRank() + ", " + String.format("%.1f", elapsedSeconds) + "s)");

                // Check if ALL active players have solved the puzzle
                int totalPlayers = server.getLobby().getPlayerCount();
                if (roundSolvers.size() >= totalPlayers) {
                    endRound("All players solved the puzzle!");
                }
            }
        }
    }

    /**
     * Concludes the round, reveals the secret answer, awards unsolved scores, and delivers updated leaderboard.
     */
    public synchronized void endRound(String reason) {
        if (state == RoundState.ENDED) {
            return;
        }

        state = RoundState.ENDED;
        if (timerTask != null) {
            timerTask.cancel(false);
        }

        // Award 0 points to all players who did not solve before round ended
        for (PlayerInfo p : server.getLobby().getPlayerList()) {
            if (!p.isSolved()) {
                leaderboard.recordRoundScore(p.getUsername(), 0, settings.getRoundDurationSeconds(), settings.getRoundDurationSeconds());
            }
        }

        // Secret answer is revealed polymorphically ONLY at round conclusion
        String secretAnswer = currentMode.getSecretAnswer();
        boolean hasNextRound = (currentRoundNumber < settings.getTotalRounds());

        if (!hasNextRound) {
            server.getLobby().setGameInProgress(false);
        }

        Leaderboard.LeaderboardSnapshot snapshot = leaderboard.getSnapshot(currentRoundNumber, settings.getTotalRounds());

        RoundEndInfo endInfo = new RoundEndInfo(
                currentRoundNumber,
                secretAnswer,
                reason,
                new ArrayList<>(roundSolvers),
                hasNextRound,
                snapshot
        );

        server.broadcast(new Message(MessageType.ROUND_END, "SERVER", endInfo));
        AppLogger.info("Round " + currentRoundNumber + " concluded (" + reason + "). Secret: " + secretAnswer);

        // 5-second countdown to next round or final winner announcement
        timerExecutor.schedule(() -> {
            synchronized (this) {
                if (hasNextRound) {
                    startNextRound();
                } else {
                    concludeMatch();
                }
            }
        }, 5, TimeUnit.SECONDS);
    }

    /**
     * Finalizes the match, identifies the winner(s), saves history, and broadcasts MATCH_OVER.
     */
    private synchronized void concludeMatch() {
        state = RoundState.WAITING;
        server.getLobby().setGameInProgress(false);

        List<PlayerScore> winners = leaderboard.getWinners();
        List<PlayerScore> standings = leaderboard.getRankedScores();
        boolean isTie = winners.size() > 1;

        MatchResult result = new MatchResult(
                settings.getMode().getDisplayName(),
                settings.getTotalRounds(),
                winners,
                standings,
                isTie
        );

        // Persist match history and top scores in %APPDATA%\GuessQuest
        HistoryStore.recordMatch(result);
        AppLogger.info("Match concluded. " + result.getWinnerDisplayString() + ". Match persisted to %APPDATA%.");

        server.broadcast(new Message(MessageType.MATCH_OVER, "SERVER", result));
    }

    /**
     * Resets leaderboard scores and restarts match with same players.
     */
    public synchronized void restartMatch() {
        startMatch(settings);
    }

    /**
     * Handles player disconnection during an active match.
     */
    public synchronized void onPlayerDisconnected(String username) {
        leaderboard.removePlayer(username);

        if (state == RoundState.RUNNING) {
            int remainingPlayers = server.getLobby().getPlayerCount();
            if (remainingPlayers < 2) {
                // Abort match gracefully if less than 2 players remain
                state = RoundState.WAITING;
                if (timerTask != null) timerTask.cancel(true);
                server.getLobby().setGameInProgress(false);

                String msg = "Opponent disconnected. Match concluded early due to insufficient players.";
                server.broadcast(new Message(MessageType.ROUND_END, "SERVER",
                        new RoundEndInfo(currentRoundNumber, currentMode.getSecretAnswer(), msg,
                                new ArrayList<>(roundSolvers), false,
                                leaderboard.getSnapshot(currentRoundNumber, settings.getTotalRounds()))));
                server.broadcastLobbyUpdate();
                AppLogger.warning("Match aborted: remaining players < 2 after disconnect of " + username);
            } else {
                // Check if all remaining players have already solved
                if (roundSolvers.size() >= remainingPlayers) {
                    endRound("All remaining players solved!");
                }
            }
        }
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

    public Leaderboard getLeaderboard() {
        return leaderboard;
    }

    public void shutdown() {
        if (timerTask != null) {
            timerTask.cancel(true);
        }
        timerExecutor.shutdownNow();
    }
}
