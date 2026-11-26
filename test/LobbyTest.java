package test;

import com.guessquest.common.PlayerInfo;
import com.guessquest.server.Lobby;
import com.guessquest.server.LobbyException;

import java.util.List;

/**
 * Unit verification suite for Lobby rules:
 * 1. Host assignment with designated host (e.g. Host_294) regardless of join order.
 * 2. Fallback host election when no designated host is set.
 * 3. Ready status toggling and synchronization.
 * 4. Start match prerequisites: host present, >= 2 players, all players ready.
 * 5. Defensive copy isolation of getPlayerList().
 */
public class LobbyTest {

    public static void main(String[] args) {
        System.out.println("[Test] Running LobbyTest...");

        testDesignatedHostAssignment();
        testFallbackHostElection();
        testReadyStatusToggling();
        testStartMatchPrerequisites();
        testDefensiveCopying();

        System.out.println("[Test] LobbyTest: All assertions passed successfully!");
    }

    private static void testDesignatedHostAssignment() {
        Lobby lobby = new Lobby();
        lobby.setDesignatedHostUsername("Host_294");

        try {
            // Player_1 joins first
            PlayerInfo p1 = lobby.addPlayer("id-1", "Player_1");
            assertTrue(!p1.isHost(), "Player_1 must NOT be host when connecting before designated host");
            assertTrue(!p1.isReady(), "Player_1 must start in WAITING (not ready) status");
            assertTrue(!lobby.isHostPresent(), "Host must not be present before Host_294 connects");

            // Host_294 joins second
            PlayerInfo pHost = lobby.addPlayer("id-host", "Host_294");
            assertTrue(pHost.isHost(), "Host_294 must be marked as HOST regardless of join order");
            assertTrue(pHost.isReady(), "Host_294 must start as READY");
            assertTrue(lobby.isHostPresent(), "Host must be present after Host_294 connects");
            assertTrue("id-host".equals(lobby.getHostId()), "Host ID must match Host_294");

            // Player_2 joins third
            PlayerInfo p2 = lobby.addPlayer("id-2", "Player_2");
            assertTrue(!p2.isHost(), "Player_2 must NOT be host");
            assertTrue(!p2.isReady(), "Player_2 must start in WAITING status");

            System.out.println("  -> testDesignatedHostAssignment: PASS");
        } catch (LobbyException e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    private static void testFallbackHostElection() {
        Lobby lobby = new Lobby();
        // No designated host set: first to connect is host
        try {
            PlayerInfo p1 = lobby.addPlayer("id-a", "Alice");
            assertTrue(p1.isHost(), "Alice must be host in ad-hoc lobby");

            PlayerInfo p2 = lobby.addPlayer("id-b", "Bob");
            assertTrue(!p2.isHost(), "Bob must be regular player");

            System.out.println("  -> testFallbackHostElection: PASS");
        } catch (LobbyException e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    private static void testReadyStatusToggling() {
        Lobby lobby = new Lobby();
        lobby.setDesignatedHostUsername("Host_294");

        try {
            PlayerInfo pHost = lobby.addPlayer("id-host", "Host_294");
            PlayerInfo p1 = lobby.addPlayer("id-1", "Player_1");

            assertTrue(!p1.isReady(), "Player_1 initially not ready");

            // Toggle Ready ON
            lobby.toggleReady("id-1");
            PlayerInfo p1Updated = lobby.getPlayer("id-1");
            assertTrue(p1Updated.isReady(), "Player_1 must be READY after 1st toggle");

            // Toggle Ready OFF
            lobby.toggleReady("id-1");
            p1Updated = lobby.getPlayer("id-1");
            assertTrue(!p1Updated.isReady(), "Player_1 must be WAITING after 2nd toggle");

            // Host toggling stays ready
            lobby.toggleReady("id-host");
            assertTrue(lobby.getPlayer("id-host").isReady(), "Host must remain ready");

            System.out.println("  -> testReadyStatusToggling: PASS");
        } catch (LobbyException e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    private static void testStartMatchPrerequisites() {
        Lobby lobby = new Lobby();
        lobby.setDesignatedHostUsername("Host_294");

        try {
            // Case 1: Players in room, but Host is NOT present
            lobby.addPlayer("id-1", "Player_1");
            lobby.addPlayer("id-2", "Player_2");
            lobby.toggleReady("id-1");
            lobby.toggleReady("id-2");

            assertTrue(!lobby.canStartGame(), "Match cannot start without host present");
            try {
                lobby.validateCanStart("id-1");
                fail("Expected LobbyException when starting without host");
            } catch (LobbyException expected) {
                // Expected
            }

            // Case 2: Host joins, but only 1 player total in a fresh lobby
            Lobby singleLobby = new Lobby();
            singleLobby.setDesignatedHostUsername("Host_294");
            singleLobby.addPlayer("id-host", "Host_294");

            assertTrue(!singleLobby.canStartGame(), "Match cannot start with < 2 players");
            try {
                singleLobby.validateCanStart("id-host");
                fail("Expected LobbyException with < 2 players");
            } catch (LobbyException expected) {
                // Expected
            }

            // Case 3: Host + Player_1, but Player_1 is NOT ready
            Lobby readyCheckLobby = new Lobby();
            readyCheckLobby.setDesignatedHostUsername("Host_294");
            readyCheckLobby.addPlayer("id-host", "Host_294");
            readyCheckLobby.addPlayer("id-1", "Player_1");

            assertTrue(!readyCheckLobby.canStartGame(), "Match cannot start when Player_1 is not ready");

            // Case 4: Host + Player_1, Player_1 toggles READY
            readyCheckLobby.toggleReady("id-1");
            assertTrue(readyCheckLobby.canStartGame(), "Match CAN start when host present and all ready");
            readyCheckLobby.validateCanStart("id-host"); // Must not throw exception

            System.out.println("  -> testStartMatchPrerequisites: PASS");
        } catch (LobbyException e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    private static void testDefensiveCopying() {
        Lobby lobby = new Lobby();
        lobby.setDesignatedHostUsername("Host_294");
        try {
            lobby.addPlayer("id-1", "Player_1");
            assertTrue(!lobby.getPlayer("id-1").isReady(), "Player_1 initially not ready");

            List<PlayerInfo> list = lobby.getPlayerList();
            assertTrue(list.size() == 1, "List must contain 1 player");

            // Mutate the returned copy
            list.get(0).setReady(true);

            // Verify internal lobby state was NOT mutated
            assertTrue(!lobby.getPlayer("id-1").isReady(), "Internal PlayerInfo must not be modified by external copy");

            System.out.println("  -> testDefensiveCopying: PASS");
        } catch (LobbyException e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("[ASSERTION FAILED] " + message);
        }
    }

    private static void fail(String message) {
        throw new AssertionError("[TEST FAILED] " + message);
    }
}
