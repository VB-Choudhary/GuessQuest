# GuessQuest — System Architecture & Design Specification

**Project:** Multiplayer Number and Word Game (Project 9)  
**Author:** Roll No: 294, Section C  
**Review Dates:** 18–19 Nov 2026  
**Language & Platform:** Pure Java 21 LTS, Swing/AWT GUI, TCP Sockets, Zero External Libraries  

---

## 1. System Architecture Overview

GuessQuest implements a **Server-Authoritative Client-Server Architecture** over reliable TCP/IP connections. 

```
                                  +---------------------------------------+
                                  |            GUESSQUEST HOST            |
                                  |                                       |
                                  |  +---------------------------------+  |
                                  |  |          Swing UI (EDT)         |  |
                                  |  |   (HostDashboardPanel / Lobby)  |  |
                                  |  +----------------+----------------+  |
                                  |                   |                   |
                                  |                   v                   |
                                  |  +---------------------------------+  |
                                  |  |           GameServer            |  |
                                  |  |  - ServerSocket (Port 5294)     |  |
                                  |  |  - Accept Loop Thread           |  |
                                  |  |  - ConcurrentHashMap clients    |  |
                                  |  |  - Lobby & RoundManager         |  |
                                  |  |  - ScheduledExecutorService     |  |
                                  |  +-------+-----------------+-------+  |
                                  +----------|-----------------|----------+
                                             | TCP             | TCP
                    +------------------------+                 +------------------------+
                    | Socket (Port 5294)                               | Socket (Port 5294)
                    v                                                  v
+---------------------------------------+          +---------------------------------------+
|          CLIENT 1 (REMOTE)            |          |          CLIENT 2 (REMOTE)            |
|                                       |          |                                       |
|  +---------------------------------+  |          |  +---------------------------------+  |
|  |         GameClient              |  |          |  |         GameClient              |  |
|  |  - java.net.Socket              |  |          |  |  - java.net.Socket              |  |
|  |  - ObjectOutputStream (sync)    |  |          |  |  - ObjectOutputStream (sync)    |  |
|  |  - Listener Thread              |  |          |  |  - Listener Thread              |  |
|  +----------------+----------------+  |          |  +----------------+----------------+  |
|                   | SwingUtilities    |          |                   | SwingUtilities    |
|                   v .invokeLater()    |          |                   v .invokeLater()    |
|  +---------------------------------+  |          |  +---------------------------------+  |
|  |          Swing UI (EDT)         |  |          |  |          Swing UI (EDT)         |  |
|  |    GamePanel / WinnerPanel      |  |          |  |    GamePanel / WinnerPanel      |  |
|  +---------------------------------+  |          |  +---------------------------------+  |
+---------------------------------------+          +---------------------------------------+
```

---

## 2. Concurrency & Threading Model

Every component in GuessQuest runs on a designated thread to prevent deadlocks, race conditions, and UI freezing.

```
+----------------------------+-----------------------+-------------------------------------------------------+
| Thread Name                | Creator / Owner       | Primary Responsibility                                |
+----------------------------+-----------------------+-------------------------------------------------------+
| AWT-EventQueue-0 (EDT)     | Java Swing Runtime    | Dispatches button clicks, renders panels, repaints.   |
| Server-Accept-Loop         | GameServer            | Blocks on serverSocket.accept() awaiting connections. |
| ClientHandler-[username]   | GameServer            | One per connected client. Reads serialized Messages.  |
| Client-Listener-[username] | GameClient            | Listens for incoming server broadcasts & feedbacks.   |
| Round-Countdown-Timer      | RoundManager          | ScheduledExecutorService ticking 1s round countdowns. |
| Heartbeat-Pinger           | GameClient / Handler  | Periodically sends PING to detect broken sockets.      |
+----------------------------+-----------------------+-------------------------------------------------------+
```

### Thread Safety Principles Enforced:
1. **Swing EDT Isolation**: Background socket threads never touch Swing components directly. All UI mutations are submitted via `SwingUtilities.invokeLater(Runnable)`.
2. **Synchronized Socket Writing**: Outgoing stream access is guarded by `synchronized (outLock)` within `GameClient` and `ClientHandler` so interleaved packets never corrupt the Object Serialization stream.
3. **Thread-Safe Collections**: Active connections are stored in a `ConcurrentHashMap<String, ClientHandler>`. Round solve orders use thread-safe synchronized sets and lists.

---

## 3. Protocol Specification (Message Table)

All communication uses `com.guessquest.common.Message` containing:
- `MessageType type`: Enum defining operation
- `String sender`: Username or "SERVER"
- `Serializable payload`: Data object transfer
- `long timestamp`: System epoch millisecond timestamp

| Message Type | Direction | Payload Type | Description |
| :--- | :--- | :--- | :--- |
| `LOGIN_REQUEST` | Client -> Server | `String` (requested name) | Player requests entry into the lobby. |
| `LOGIN_RESPONSE` | Server -> Client | `Boolean` (success/fail) | Server grants or denies lobby entry. |
| `LOBBY_STATE` | Server -> Client | `List<PlayerInfo>` | Full snapshot of current players and ready states. |
| `TOGGLE_READY` | Client -> Server | `Boolean` (ready state) | Player indicates they are prepared to play. |
| `KICK_PLAYER` | Host -> Server | `String` (target username) | Host disconnects an unwanted player. |
| `GAME_START` | Server -> Client | `GameSettings` | Server signals game start with mode and rounds. |
| `ROUND_START` | Server -> Client | `RoundClue` | Signals start of a round with clue and timer. |
| `GUESS_SUBMIT` | Client -> Server | `String` (guess text) | Player submits a number or word guess. |
| `GUESS_FEEDBACK` | Server -> Client | `GuessFeedback` | Private response (e.g. HIGHER, LOWER, INCORRECT). |
| `PLAYER_SOLVED` | Server -> All | `String` (username) | Public notice that a player found the answer. |
| `ROUND_END` | Server -> All | `RoundEndInfo` | Secret revealed, round points awarded, standings. |
| `MATCH_END` | Server -> All | `MatchResult` | Final leaderboard and winner announcement. |
| `RESET_TO_LOBBY` | Host -> Server | `null` | Host resets the session for another game. |
| `SERVER_SHUTDOWN` | Server -> All | `String` (reason) | Server alerts all clients before terminating. |
| `PING` / `PONG` | Bi-directional | `Long` | Low-overhead connection heartbeat check. |

---

## 4. Key Design Decisions & Architectural Rationales

### 1. Why Server-Authoritative?
- **Decision:** Secret numbers and words are never transmitted to clients until `ROUND_END`.
- **Reason:** In LAN games, a curious player running a network packet sniffer (like Wireshark) could inspect incoming messages. Keeping the secret server-side guarantees zero client-side cheating.

### 2. Why Java Object Serialization?
- **Decision:** Used `ObjectOutputStream` and `ObjectInputStream` rather than JSON or XML.
- **Reason:** The project specification strictly forbids external third-party libraries (no Jackson, Gson, or fastjson). Standard Java Serialization allows type-safe, rich object graphs (enums, lists, composite classes) out-of-the-box using pure Java 21 standard library.

### 3. Why Strategy Pattern for Game Modes?
- **Decision:** Created the `GameMode` interface with implementations `NumberMode` and `WordMode`.
- **Reason:** Conforms to the Open/Closed Principle (SOLID). If a future update introduces a "Math Trivia" or "Geography Quiz" mode, new modes can be added without rewriting the networking or lobby subsystems.

### 4. Why `ScheduledExecutorService` instead of `Thread.sleep()`?
- **Decision:** Round timers use `Executors.newSingleThreadScheduledExecutor()`.
- **Reason:** `Thread.sleep()` in game loops holds locks and prevents responsive thread cancellation. `ScheduledExecutorService` can be cleanly cancelled (`future.cancel(true)`) instantly when all players solve ahead of time.

### 5. Why `%APPDATA%\GuessQuest` for Persistence?
- **Decision:** Files (`settings.properties`, `match_history.csv`, `all_time_top_scores.dat`, `words.txt`, logs) are written to `%APPDATA%\GuessQuest`.
- **Reason:** When installed under `C:\Program Files\GuessQuest`, standard users lack write permissions to the install directory. Writing to user app data prevents Windows `AccessDeniedException` and UAC permission elevation prompts.
