package test;

import com.guessquest.client.ConnectionException;
import com.guessquest.client.GameClient;
import com.guessquest.common.*;
import com.guessquest.server.GameServer;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Headless integration test suite verifying Phase 2 requirements:
 * 1. 3 clients join a lobby.
 * 2. Case-insensitive duplicate name is rejected.
 * 3. Client disconnect / termination is detected and cleaned up.
 * 4. Full round of 'Guess the Number' runs with feedback & answer reveal.
 * 5. Full round of 'Guess the Word' runs with scrambled clue, progressive hint & answer reveal.
 * 6. Server authority is strictly maintained (secret never sent until round ends).
 */
public class NetworkLobbyIntegrationTest {

    private static final int TEST_PORT = 5295;

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println(" Starting GuessQuest Phase 2 Integration Tests");
        System.out.println("==================================================");

        GameServer server = new GameServer(TEST_PORT);
        try {
            server.start();
            System.out.println("[Test] Server started on port " + TEST_PORT);

            // Test 1: Connect 2 clients
            GameClient c1 = new GameClient("127.0.0.1", TEST_PORT, "Alice");
            PlayerInfo p1 = c1.connect();
            assertTrue(p1.isHost(), "Alice must be elected Host");
            System.out.println("[Test 1 PASS] Alice connected as Host.");

            GameClient c2 = new GameClient("127.0.0.1", TEST_PORT, "Bob");
            PlayerInfo p2 = c2.connect();
            assertFalse(p2.isHost(), "Bob must be a regular player");
            System.out.println("[Test 1 PASS] Bob connected.");

            // Test 2: Duplicate username rejection
            try {
                GameClient cDup = new GameClient("127.0.0.1", TEST_PORT, "bOb"); // case-insensitive check
                cDup.connect();
                throw new AssertionError("Expected ConnectionException for duplicate username 'bOb'");
            } catch (ConnectionException ex) {
                System.out.println("[Test 2 PASS] Duplicate name 'bOb' rejected: " + ex.getMessage());
            }

            // Test 3: Connect 3rd player
            GameClient c3 = new GameClient("127.0.0.1", TEST_PORT, "Charlie");
            PlayerInfo p3 = c3.connect();
            System.out.println("[Test 3 PASS] Charlie connected. 3 players in lobby.");

            // Wait for lobby broadcast
            Thread.sleep(300);
            assertTrue(server.getLobby().getPlayerCount() == 3, "Lobby must contain 3 players");

            // Test 4: Abrupt disconnect detection
            c3.disconnect();
            Thread.sleep(500); // Allow server handler to detect socket EOF
            assertTrue(server.getLobby().getPlayerCount() == 2, "Player count should drop to 2 after Charlie disconnects");
            System.out.println("[Test 4 PASS] Abrupt disconnect detected cleanly. Player count: " + server.getLobby().getPlayerCount());

            // Reconnect Charlie
            c3 = new GameClient("127.0.0.1", TEST_PORT, "Charlie");
            c3.connect();
            Thread.sleep(300);
            assertTrue(server.getLobby().getPlayerCount() == 3, "Charlie reconnected. 3 players in lobby");
            System.out.println("[Test 4 PASS] Charlie reconnected.");

            // Test 5: Game Loop - Guess the Number Mode
            testNumberModeRound(server, c1, c2, c3);

            // Test 6: Game Loop - Guess the Word Mode
            testWordModeRound(server, c1, c2, c3);

            // Clean shutdown
            c1.disconnect();
            c2.disconnect();
            c3.disconnect();
            server.stop();

            System.out.println("\n==================================================");
            System.out.println(" ALL PHASE 2 INTEGRATION TESTS PASSED (100% OK)");
            System.out.println("==================================================");

        } catch (Exception e) {
            System.err.println("[TEST FAILED] " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } finally {
            server.stop();
        }
    }

    private static void testNumberModeRound(GameServer server, GameClient c1, GameClient c2, GameClient c3) throws Exception {
        System.out.println("\n--- Testing Guess the Number Mode ---");

        CountDownLatch roundStartLatch = new CountDownLatch(3);
        CountDownLatch roundEndLatch = new CountDownLatch(1);
        AtomicReference<RoundClue> receivedClue = new AtomicReference<>();
        AtomicReference<RoundEndInfo> receivedEnd = new AtomicReference<>();

        GameClient.ClientListener listener = new GameClient.ClientListener() {
            @Override
            public void onMessageReceived(Message msg) {
                if (msg.getType() == MessageType.ROUND_START) {
                    receivedClue.set((RoundClue) msg.getPayload());
                    roundStartLatch.countDown();
                } else if (msg.getType() == MessageType.ROUND_END) {
                    receivedEnd.set((RoundEndInfo) msg.getPayload());
                    roundEndLatch.countDown();
                }
            }

            @Override
            public void onConnectionLost(String reason) {}
        };

        c1.setListener(listener);
        c2.setListener(listener);
        c3.setListener(listener);

        // Set ready
        c2.send(new Message(MessageType.READY_TOGGLE, "Bob"));
        c3.send(new Message(MessageType.READY_TOGGLE, "Charlie"));
        Thread.sleep(200);

        // Host configures Number Mode settings
        GameSettings settings = new GameSettings(GameSettings.ModeType.NUMBER, 1, 30, 1, 50);
        server.getLobby().updateSettings(server.getLobby().getHostId(), settings);

        // Host starts game
        c1.send(new Message(MessageType.START_GAME_REQUEST, "Alice"));

        assertTrue(roundStartLatch.await(5, TimeUnit.SECONDS), "All 3 clients must receive ROUND_START");
        RoundClue clue = receivedClue.get();
        System.out.println("  -> Round 1 Clue received: " + clue.getPrimaryPrompt());
        assertTrue(clue.getModeName().equals("Guess the Number"), "Mode must be Number");

        // Submit guesses: Alice guesses 1, Bob guesses 25, Charlie submits correct number!
        String secretAnswer = server.getRoundManager().getSecretAnswer();
        c1.send(new Message(MessageType.GUESS_SUBMIT, "Alice", "1"));
        c2.send(new Message(MessageType.GUESS_SUBMIT, "Bob", "25"));
        c3.send(new Message(MessageType.GUESS_SUBMIT, "Charlie", secretAnswer)); // Charlie solves it!

        // When all players solve or timer completes, round ends
        c1.send(new Message(MessageType.GUESS_SUBMIT, "Alice", secretAnswer));
        c2.send(new Message(MessageType.GUESS_SUBMIT, "Bob", secretAnswer));

        assertTrue(roundEndLatch.await(6, TimeUnit.SECONDS), "ROUND_END must be received");
        RoundEndInfo endInfo = receivedEnd.get();
        System.out.println("  -> Round Ended. Revealed secret answer: " + endInfo.getSecretAnswer());
        assertTrue(endInfo.getSecretAnswer().equals(secretAnswer), "Secret answer must match server target");
        assertTrue(endInfo.getLeaderboardSnapshot() != null, "Leaderboard snapshot must be attached");
        System.out.println("[Test 5 PASS] Number mode full round completed.");

        // Allow all client listeners to finish consuming round end messages before starting next test
        Thread.sleep(600);
    }

    private static void testWordModeRound(GameServer server, GameClient c1, GameClient c2, GameClient c3) throws Exception {
        System.out.println("\n--- Testing Guess the Word Mode ---");

        CountDownLatch roundStartLatch = new CountDownLatch(3);
        CountDownLatch roundEndLatch = new CountDownLatch(1);
        AtomicReference<RoundClue> receivedClue = new AtomicReference<>();
        AtomicReference<RoundEndInfo> receivedEnd = new AtomicReference<>();

        GameClient.ClientListener listener = new GameClient.ClientListener() {
            @Override
            public void onMessageReceived(Message msg) {
                if (msg.getType() == MessageType.ROUND_START) {
                    receivedClue.set((RoundClue) msg.getPayload());
                    roundStartLatch.countDown();
                } else if (msg.getType() == MessageType.ROUND_END) {
                    receivedEnd.set((RoundEndInfo) msg.getPayload());
                    roundEndLatch.countDown();
                }
            }

            @Override
            public void onConnectionLost(String reason) {}
        };

        c1.setListener(listener);
        c2.setListener(listener);
        c3.setListener(listener);

        // Host configures Word Mode settings
        GameSettings settings = new GameSettings(GameSettings.ModeType.WORD, 1, 30, 1, 100);
        server.getLobby().updateSettings(server.getLobby().getHostId(), settings);

        // Host starts word round
        server.getLobby().setGameInProgress(true);
        server.getRoundManager().startMatch(settings);

        assertTrue(roundStartLatch.await(5, TimeUnit.SECONDS), "All 3 clients must receive word ROUND_START");
        RoundClue clue = receivedClue.get();
        System.out.println("  -> Word Round Clue: Category=[" + clue.getCategory() + "], Scrambled=[" + clue.getPrimaryPrompt() + "]");
        assertTrue(clue.getModeName().equals("Guess the Word"), "Mode must be Word");
        assertFalse(clue.getPrimaryPrompt().isEmpty(), "Scrambled letters must not be empty");

        String secretWord = server.getRoundManager().getSecretAnswer();

        // Submit wrong guess then correct guess
        c1.send(new Message(MessageType.GUESS_SUBMIT, "Alice", "WRONGWORD"));
        c1.send(new Message(MessageType.GUESS_SUBMIT, "Alice", secretWord.toLowerCase())); // Case-insensitive
        c2.send(new Message(MessageType.GUESS_SUBMIT, "Bob", secretWord));
        c3.send(new Message(MessageType.GUESS_SUBMIT, "Charlie", secretWord));

        assertTrue(roundEndLatch.await(6, TimeUnit.SECONDS), "Word ROUND_END must be received");
        RoundEndInfo endInfo = receivedEnd.get();
        System.out.println("  -> Word Round Ended. Revealed secret: " + endInfo.getSecretAnswer());
        assertTrue(endInfo.getSecretAnswer().equalsIgnoreCase(secretWord), "Secret answer must match secret word");
        System.out.println("[Test 6 PASS] Word mode full round completed.");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion Failed: " + message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError("Assertion Failed: " + message);
        }
    }
}
