# GuessQuest — 42 Comprehensive Viva Questions & Answers

**Project:** Multiplayer Number and Word Game (Project 9)  
**Author:** Roll No: 294, Section C  
**Review Dates:** 18–19 Nov 2026  
**Language & Runtime:** Pure Java 21 LTS  

---

### Category 1: Networking & TCP Sockets

#### Q1: Why did you choose TCP over UDP for this multiplayer game?
**Answer:** TCP is a connection-oriented, reliable protocol providing guaranteed delivery, error checking, and strict packet ordering. In a trivia/guessing game, missing a guess packet or receiving clues out of order would ruin the game state. UDP is faster for fast-paced action games (like FPS), but TCP is ideal for stateful turn-based/round-based games.  
*(Hinglish: Agar guess drop ho gaya ya round-end message miss ho gaya toh game atak jayega. Isliye TCP ka reliable delivery zaroori hai.)*

#### Q2: What happens under the hood when `ServerSocket.accept()` is called?
**Answer:** `accept()` is a blocking method. It halts the execution of the calling thread (`Server-Accept-Loop`) until an incoming TCP connection completes the 3-way handshake (`SYN`, `SYN-ACK`, `ACK`). Once completed, `accept()` returns a new `java.net.Socket` instance dedicated exclusively to communicating with that specific client, freeing the server socket to listen for the next client.

#### Q3: What is port `5294` and why did you choose it?
**Answer:** Ports below 1024 are reserved system/well-known ports (HTTP 80, SSH 22). Ports between 1024 and 65535 are registered/dynamic ports available for user applications. We chose `5294` by combining default game convention with roll number `294`.

#### Q4: Why did you enable `setTcpNoDelay(true)` on the sockets?
**Answer:** By default, TCP uses Nagle’s algorithm to combine small data packets into larger ones to optimize bandwidth. Calling `setTcpNoDelay(true)` disables Nagle's algorithm, forcing packets to be sent immediately. This reduces network latency for real-time guess submissions and countdown ticks.

#### Q5: How do you find the local host IP to share with other LAN players?
**Answer:** `com.guessquest.util.NetUtil` iterates through all network interfaces via `NetworkInterface.getNetworkInterfaces()`. It filters for interfaces that are up, non-loopback, non-virtual, and have bound IPv4 site-local addresses (`192.168.x.x` or `10.x.x.x`).

#### Q6: What happens if a player enters an invalid or unreachable IP address?
**Answer:** `Validator.validateIpOrHostname()` first performs regex and numeric octet validation. During connection, `socket.connect(endpoint, 5000)` sets a 5-second timeout. If the host does not respond within 5 seconds, a `SocketTimeoutException` is caught and wrapped in a user-friendly `ConnectionException`, showing "Unable to reach server" without freezing the UI.

#### Q7: What is the purpose of the Heartbeat (PING/PONG)?
**Answer:** If a client silently loses Wi-Fi or their laptop lid closes without sending a TCP `FIN` packet (a half-open socket), standard sockets would remain open indefinitely. The heartbeat mechanism sends a small `PING` packet periodically. If no `PONG` returns before the socket timeout (`setSoTimeout(30000)`), the handler cleans up the dead connection.

#### Q8: How does the server prevent two players from taking the same username?
**Answer:** When `LOGIN_REQUEST` is processed, `GameServer` converts the requested name to lowercase and checks if it exists in the active client map. If it exists, the server rejects the login with `LOGIN_RESPONSE(false, "Username already taken")`.

---

### Category 2: Multithreading & Concurrency

#### Q9: Explain your threading model. Why use a "Thread-per-client" architecture?
**Answer:** The server accepts multiple clients. Because reading from a socket is a blocking I/O operation (`inStream.readObject()`), a single thread cannot wait on multiple clients at once. By dedicating one `ClientHandler` thread per client, each client can send guesses and messages independently at any millisecond without blocking other players.

#### Q10: Why did you use `ConcurrentHashMap` instead of a standard `HashMap` on the server?
**Answer:** `HashMap` is not thread-safe. If one thread iterates over players to broadcast a message while another thread joins or disconnects (mutating the map), `HashMap` throws a `ConcurrentModificationException` or suffers race conditions. `ConcurrentHashMap` uses bucket-level lock striping, allowing concurrent reads and writes safely without blocking the entire table.

#### Q11: What is the difference between `SwingUtilities.invokeLater()` and `SwingUtilities.invokeAndWait()`?
**Answer:** `invokeLater(Runnable)` posts a task onto the Event Dispatch Thread (EDT) queue and returns immediately (asynchronous). `invokeAndWait(Runnable)` blocks the calling thread until the EDT finishes executing the task. In GuessQuest, network listener threads use `invokeLater()` so networking is never blocked waiting for GUI repainting.

#### Q12: Why is the Event Dispatch Thread (EDT) important in Java Swing?
**Answer:** Swing components (like `JLabel`, `JButton`, `CardLayout`) are single-threaded and not synchronized. If a background socket thread modifies a `JLabel` while the EDT is repainting it, visual glitches, race conditions, or JVM UI deadlocks occur. All UI updates must be dispatched to the EDT.

#### Q13: Why did you synchronize `GameClient.send()`?
**Answer:** If the user clicks "Submit" while a background heartbeat thread sends a `PING`, both threads would write bytes to `ObjectOutputStream` simultaneously. Without synchronization (`synchronized (outLock)`), their byte streams would interleave, corrupting the serialization headers and crashing the socket.

#### Q14: How does the round countdown timer work without freezing the game?
**Answer:** We use `ScheduledExecutorService` (`Executors.newSingleThreadScheduledExecutor()`), which runs the 1-second countdown task on an independent worker thread. When the round concludes or all players solve, `future.cancel(true)` cleanly terminates the timer without blocking any socket or UI threads.

#### Q15: What is a deadlock, and how did you prevent deadlocks in GuessQuest?
**Answer:** A deadlock occurs when Thread A holds Lock 1 and waits for Lock 2, while Thread B holds Lock 2 and waits for Lock 1. In GuessQuest, we avoid nested locks: socket write locks are isolated, and lobby state updates are centralized within synchronized blocks on the `Lobby` object alone, eliminating circular wait conditions.

#### Q16: What is the difference between Platform Threads and Virtual Threads (introduced in Java 21)?
**Answer:** Platform threads are 1:1 wrappers around underlying Operating System kernel threads (heavy, ~1MB stack). Virtual threads (Project Loom) are lightweight user-mode threads managed directly by the JVM. GuessQuest is engineered to run seamlessly on both, using platform threads with named thread factories (`Thread.ofPlatform().name(...)`).

---

### Category 3: GUI & Swing Lifecycle

#### Q17: Why did you use `CardLayout` for screen navigation?
**Answer:** `CardLayout` treats each screen as a "card" inside a single root container. Rather than opening and closing multiple separate `JFrame` windows (which causes flickering and messy taskbar clutter), `CardLayout.show(container, "SCREEN_NAME")` swaps the visible panel instantly inside the same main window.

#### Q18: How did you implement custom themes and buttons without third-party Look-and-Feels?
**Answer:** In `ui/Theme.java`, we define constants for deep teal `#0F2A3D`, neon lime `#B6F23C`, and custom fonts. In `Theme.createPrimaryButton()`, we attach a custom `MouseListener` to dynamically change the background color on hover, and set custom borders with padding, providing a polished, modern aesthetic purely using standard Java2D and Swing.

#### Q19: How did you generate the application logo and multi-size Windows icons?
**Answer:** `tools/IconGenerator.java` uses `java.awt.Graphics2D` with anti-aliasing and rendering hints to draw a vector-like glowing compass badge with a centered question mark. It renders dimensions at 16, 32, 48, 64, 128, and 256 pixels, and programmatically writes standard binary ICO format headers to output `guessquest.ico`.

#### Q20: What is the purpose of `frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE)`?
**Answer:** We intercept window close events using a `WindowListener`. If a host or active player clicks the 'X' button, GuessQuest intercepts it, cleanly sends a disconnect message or server shutdown alert to peers, terminates background threads, and then invokes `System.exit(0)`.

#### Q21: What is the role of `JScrollPane` and `JScrollBar` in the guess feedback history?
**Answer:** In `GamePanel`, every guess and hint is added to a vertical `JPanel` inside a `JScrollPane`. When a new guess is added, we automatically adjust the vertical scroll bar to the bottom (`scrollPane.getVerticalScrollBar().setValue(...)`) so players immediately see their latest feedback.

#### Q22: How does the Winner screen celebrate the game conclusion?
**Answer:** `WinnerPanel` receives a `MatchResult` containing the sorted leaderboard. It highlights the 1st place champion in gold/neon lime, shows podium rankings, and if the client is the host, enables "Play Again" (same lobby) or "New Game" buttons.

---

### Category 4: Architecture & Design Patterns

#### Q23: What design patterns did you use in GuessQuest?
**Answer:**
1. **Strategy Pattern**: `GameMode` interface with `NumberMode` and `WordMode` algorithms.
2. **Observer Pattern**: `ClientListener` interface allowing UI panels to register for server events.
3. **Singleton / Centralized Store**: `SettingsStore` and `AppLogger` provide single global access points for application config and logging.
4. **MVC (Model-View-Controller) separation**: UI panels (View) take input and pass it to `GameClient` (Controller), while `RoundManager` and `PlayerScore` hold the game state (Model).

#### Q24: What is the Server-Authoritative model, and why is it essential?
**Answer:** In a server-authoritative architecture, only the server holds the truth of the game (the secret number or word). The client only submits player guesses and receives clues. If a hacker inspects client memory or decompiles the client JAR, they cannot extract the secret answer because it literally does not exist on the client machine until the server reveals it.

#### Q25: How does the Number Mode strategy evaluate guesses?
**Answer:** `NumberMode` parses the input integer. If invalid, it returns `INVALID_INPUT`. If valid, it compares the guess against the server's secret integer:
- If `guess < secret`, returns `HIGHER`.
- If `guess > secret`, returns `LOWER`.
- If `guess == secret`, returns `CORRECT`.

#### Q26: How does the Word Mode strategy handle hints and scrambled letters?
**Answer:** `WordMode` picks a secret word from `WordRepository`. It scrambles the characters using `Collections.shuffle()`. When players guess incorrectly 3 times, `WordMode` reveals an unrevealed letter at its true index in the progressive clue (e.g. `P _ _ H O N`), rewarding persistent players without giving away the full answer immediately.

#### Q27: How does `ScoreCalculator` award points and break ties?
**Answer:**
- **Placement points:** 1st solver gets 100 points, 2nd gets 70, 3rd gets 50, 4th gets 30, subsequent get 10 points. Unsolved gets 0.
- **Speed bonus:** Remaining seconds $\times 2$.
- **Tie-breaker:** 1) Total points, 2) Most rounds won, 3) Lowest cumulative solve time.

#### Q28: How does the Host Dashboard differ from standard player lobbies?
**Answer:** Only the host has the privileges to modify game parameters (changing mode, round count, round time limits), kick unruly players, and click the "Start Game" button. The server verifies that incoming configuration messages originate strictly from the host's socket.

---

### Category 5: File Handling, Persistence & Serialization

#### Q29: What is `serialVersionUID` and why is it critical?
**Answer:** `serialVersionUID` is a unique 64-bit hash identifying the version of a `Serializable` class. If omitted, the Java runtime generates one automatically at runtime based on class structure. If a client and server are compiled slightly differently, their generated hashes mismatch, throwing an `InvalidClassException`. Defining `private static final long serialVersionUID = 1L;` explicitly guarantees serialization compatibility.

#### Q30: What is the difference between `ObjectOutputStream` and `DataOutputStream`?
**Answer:** `DataOutputStream` writes primitive Java types (ints, doubles, UTF strings). `ObjectOutputStream` writes entire object graphs, preserving object references, arrays, and complex nested composite objects via object serialization.

#### Q31: Why do you store application files in `%APPDATA%\GuessQuest`?
**Answer:** Windows restricts standard non-admin users from writing to `C:\Program Files`. If our game attempted to write match history or log files in its installation directory, it would crash with `java.nio.file.AccessDeniedException`. `%APPDATA%` (`C:\Users\<User>\AppData\Roaming`) is the standard Windows directory for user-specific application data.

#### Q32: What is stored in `match_history.csv`?
**Answer:** Every finished game appends a row: `Timestamp, GameMode, TotalRounds, PlayerCount, WinnerName, FinalScores`. Using CSV allows users to view match history inside Excel or standard text editors.

#### Q33: How does binary serialization work in `HistoryStore.saveTopScoresSerialized()`?
**Answer:** It serializes a `List<PlayerScore>` directly to `all_time_top_scores.dat` using `ObjectOutputStream`. On app startup, `HistoryStore` deserializes this file with `ObjectInputStream` to restore the all-time leaderboard cache.

#### Q34: What is your fallback mechanism if `words.txt` is missing on disk?
**Answer:** `WordRepository` checks:
1. First, `%APPDATA%\GuessQuest\words.txt`.
2. If missing, it extracts the internal copy embedded inside the JAR file (`/data/words.txt`).
3. If I/O completely fails, it loads a hardcoded Java array of 60+ categorized words across Science, Geography, Animals, Tech, and Movies.

---

### Category 6: Error Handling, Security & Resilience

#### Q35: What happens if a player disconnects abruptly during an active round?
**Answer:** The disconnected player's `ClientHandler` thread encounters an `EOFException` or `SocketException`. The server safely catches this, removes the player from the `ConcurrentHashMap`, informs the `RoundManager`, and broadcasts `PLAYER_DISCONNECTED` to all remaining players. If only 1 player remains, the game gracefully pauses or concludes with a clear notice.

#### Q36: What happens if the Host closes the server mid-game?
**Answer:** The server's shutdown hook or `close()` method broadcasts `MessageType.SERVER_SHUTDOWN` to all connected clients. Clients catch this, display an information dialog "Host has closed the server", close their sockets, and navigate back to the main Start screen cleanly.

#### Q37: How do you prevent Java Serialization vulnerabilities?
**Answer:** Java deserialization can be exploited if untrusted objects are deserialized arbitrarily. In GuessQuest, we only read objects cast to our internal sealed `com.guessquest.common.Message` type, and validate the `MessageType` enum immediately upon receipt.

#### Q38: How does `AppLogger` handle log rotation?
**Answer:** `AppLogger` uses `java.util.logging.FileHandler` with a file pattern `%APPDATA%/GuessQuest/guessquest.log` configured with a 1MB size limit and 2 rolling log generations (`limit=1048576, count=2, append=true`), ensuring logs never fill the user's hard drive.

---

### Category 7: Java 21 & Packaging

#### Q39: What is `jlink` and how does GuessQuest benefit from it?
**Answer:** `jlink` is the Java modular runtime linker. Standard JDK installations are over 300MB. GuessQuest uses `jlink` (via `jpackage --add-modules`) to extract only the 3 modules our app requires (`java.base`, `java.desktop`, `java.logging`), producing an ultra-compact embedded runtime (~40MB).

#### Q40: What is the purpose of `jpackage`?
**Answer:** Introduced in JDK 16 and standard in JDK 21, `jpackage` packages a Java application into a native platform installer or executable (`.exe` on Windows, `.dmg` on macOS, `.deb`/`.rpm` on Linux) that bundles its own private Java runtime so end users don't need to manually install Java.

#### Q41: Why does `jpackage` on Windows require WiX Toolset v3?
**Answer:** When creating single-file `.msi` or `.exe` Windows installers, `jpackage` internally calls `candle.exe` (WiX compiler) and `light.exe` (WiX linker). WiX v4/v5 restructured their CLI to `wix.exe`, so OpenJDK 21 strictly requires WiX Toolset v3.11 or v3.14.

#### Q42: If you had another week to improve GuessQuest, what feature would you add?
**Answer:** I would implement TLS/SSL socket encryption (`SSLSocket` / `SSLServerSocket`) with self-signed X.509 certificates to protect LAN traffic against eavesdropping, and introduce a third game mode such as "Fast Math Duel" or "Trivia Quiz".
