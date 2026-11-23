# GuessQuest — Multiplayer Number/Word Game

[![Java](https://img.shields.io/badge/Java-21%20LTS-0F2A3D?style=for-the-badge&logo=openjdk&logoColor=B6F23C)](https://adoptium.net/)
[![Platform](https://img.shields.io/badge/Platform-Windows-0F2A3D?style=for-the-badge&logo=windows&logoColor=F5FAFF)](https://microsoft.com)
[![Architecture](https://img.shields.io/badge/Architecture-Server--Authoritative-0F2A3D?style=for-the-badge&logoColor=B6F23C)]()

**College Java Project (Section C)**  
**Project No:** Project 9 — Multiplayer Number/Word Game  
**Developer Roll No:** 294  
**Review Dates:** 18–19 Nov 2026  
**Technology Stack:** Pure Java 21 LTS (Swing/AWT, Multi-threading, TCP Sockets, Object Serialization). Zero 3rd-party dependencies.

---

## 1. Project Overview & Phase Status

GuessQuest is a server-authoritative desktop LAN multiplayer game featuring two gaming modes:
1. **Guess the Number:** Dynamic range (e.g. 1 to 100), real-time directional feedback (*Too High*, *Too Low*, *Correct*), parity hints (Even/Odd).
2. **Guess the Word:** Category-driven anagram puzzle loaded from `data/words.txt` (75+ words across Animals, Countries, Science, Sports, Technology), scrambled letter prompt, and progressive letter reveals.

### Implemented Phases:
* **Phase 1 (Setup & Look):** Build system (`build.bat`, `run.bat`, `clean.bat`), pure Java 2D binary icon generator (`guessquest.ico`), design token system (`Theme.java`), input validation (`Validator.java`).
* **Phase 2 (Game Core & Network Engine):** TCP multi-threaded socket engine, serializable message protocol, case-insensitive unique lobby management, host moderation (Kick), live server diagnostic dashboard, polymorphic Strategy GameMode engine (`RoundManager`, `NumberMode`, `WordMode`), real-time synchronized timer, and solve tracking.

---

## 2. Directory Structure

```text
GuessQuest/
├── .gitignore                      # Ignores build artifacts and temporary files
├── README.md                       # Complete guide, project manual, and viva notes
├── build.bat                       # Compiles code, runs IconGenerator, copies resources
├── run.bat                         # Launches Main on Java 21
├── clean.bat                       # Deletes out/ and temporary build files
│
├── data/
│   └── words.txt                   # Word database (category,WORD format; 75 entries)
│
├── tools/
│   └── IconGenerator.java          # Java2D generator for PNGs and binary .ico
│
├── resources/
│   └── icons/                      # Generated logo.png, guessquest.ico, icon-*.png
│
├── src/
│   └── com/
│       └── guessquest/
│           ├── app/
│           │   └── Main.java       # Main entry point (Swing EDT dispatch)
│           ├── common/
│           │   ├── MessageType.java    # Enum of all network packet commands
│           │   ├── Message.java        # Serializable envelope with timestamp
│           │   ├── PlayerInfo.java     # Player identity & solve status snapshot
│           │   ├── GameSettings.java   # Configurable session parameters
│           │   ├── RoundClue.java      # Public clue safely delivered without secret
│           │   ├── GuessFeedback.java  # Private evaluation returned to guesser
│           │   ├── RoundEndInfo.java   # Post-round summary with revealed secret
│           │   └── GuessQuestException.java # Base domain exception
│           ├── server/
│           │   ├── GameServer.java     # TCP listener, acceptor thread, broadcast router
│           │   ├── ClientHandler.java  # Dedicated socket reader thread per player
│           │   ├── Lobby.java          # Synchronized lobby state & host permissions
│           │   └── LobbyException.java # Exception for room rule violations
│           ├── client/
│           │   ├── GameClient.java     # TCP connection, background listener thread
│           │   └── ConnectionException.java # Network failure exception
│           ├── game/
│           │   ├── GameMode.java       # Strategy interface (Polymorphism)
│           │   ├── NumberMode.java     # Higher/lower number guessing strategy
│           │   ├── WordMode.java       # Anagram & letter reveal word strategy
│           │   ├── WordRepository.java # Loads data/words.txt with embedded fallback
│           │   └── RoundManager.java   # Round state machine & countdown timer
│           ├── ui/
│           │   ├── Theme.java          # Colors (#0F2A3D, #B6F23C, #F5FAFF), fonts, components
│           │   ├── MainFrame.java      # Top-level window with CardLayout & network routing
│           │   ├── StartPanel.java     # Main menu landing screen
│           │   ├── HostSetupPanel.java # Host server setup (Port 5294)
│           │   ├── HostDashboardPanel.java # Host diagnostics, LAN IP, moderation & live log
│           │   ├── JoinPanel.java      # Client connection screen (Handle, Host, Port)
│           │   ├── LobbyPanel.java     # Player gathering roster & ready toggles
│           │   ├── GamePanel.java      # Active gameplay, timer, clue banner & feedback
│           │   └── AboutDialog.java    # Project 9 & Roll 294 modal dialog
│           ├── persistence/            # (Phase 3) Leaderboard storage in %APPDATA%
│           └── util/
│               ├── NetUtil.java        # Detects local LAN IPv4 (skipping loopback/virtual)
│               └── Validator.java      # Enforces handle, host, and port constraints
│
├── test/
│   ├── ValidatorTest.java              # Unit verification harness
│   └── NetworkLobbyIntegrationTest.java# Headless multi-client integration test
└── out/
    └── classes/                        # Compiled .class files & runtime resources
```

---

## 3. How to Build & Run Multiple Instances (Testing on 1 PC)

### Step 1: Open Command Prompt and Build
```cmd
cd C:\Projects\GuessQuest
build.bat
```

### Step 2: Start Instance 1 (Host Server)
```cmd
run.bat
```
1. Click **Host Game**.
2. Keep default port `5294` (incorporating Roll No 294) and click **Launch Server**.
3. You will see the **Host Dashboard** showing `SERVER ACTIVE`, your **LAN IPv4**, listening port, and the live socket log.
4. Click **Join Lobby as Player** to join the lobby as the host player (`Host_294`).

### Step 3: Start Instance 2 (Second Player)
Open a **new** Command Prompt window (`cmd.exe`):
```cmd
cd C:\Projects\GuessQuest
run.bat
```
1. Click **Join Game**.
2. Enter Handle: `Player_Bob`, Server Host: `127.0.0.1`, Port: `5294`.
3. Click **Connect**. The player enters the lobby and appears on both screens instantly!
4. Click **Set Ready**.

### Step 4: Start Instance 3 (Third Player)
Open another Command Prompt window:
```cmd
cd C:\Projects\GuessQuest
run.bat
```
1. Click **Join Game**.
2. Try entering `player_bob` (duplicate case-insensitive name). Click **Connect**. Notice the error popup: *"Join Rejected: Username 'player_bob' is already taken in this lobby."*
3. Change Handle to `Player_Charlie` and click **Connect**.
4. Click **Set Ready**.

### Step 5: Start the Game
1. On the Host window, the **Start Match** button is now enabled (3 players, all ready).
2. Click **Start Match**.
3. All three game windows automatically flip to the **Gameplay Screen**!
4. The timer counts down in real time. Players submit guesses, receive private feedback, and see opponents' solve status live.
5. When all players solve or time runs out, the secret answer is revealed!

---

## 4. Connecting 2 Different Computers over Local Wi-Fi / LAN (Windows Firewall Setup)

To allow a friend or examiner's laptop on the same Wi-Fi/LAN network to connect to your host:

### Step 1: Find Host Computer's LAN IP
* Look at the top of your **Host Dashboard** in GuessQuest; it automatically displays your physical Wi-Fi/LAN IPv4 address (e.g. `192.168.1.15`).

### Step 2: Open Inbound Port on Windows Defender Firewall (Host PC Only)
On the **Host computer**, run Command Prompt **as Administrator** and enter this single command:
```cmd
netsh advfirewall firewall add rule name="GuessQuest Game Port" dir=in action=allow protocol=TCP localport=5294
```
*(This allows incoming TCP socket connections on port 5294 through the Windows Firewall without turning off your firewall entirely!)*

### Step 3: Connect from Client Laptop
On the second computer:
1. Launch GuessQuest using `run.bat`.
2. Click **Join Game**.
3. Enter a unique player handle (e.g. `Examiner_1`).
4. In **Server IP Address**, enter the Host PC's LAN IP (e.g. `192.168.1.15`).
5. Enter port `5294` and click **Connect**.

---

## 5. End-to-End Execution Traces for Viva

### Trace 1: "Client Joins the Lobby" (Network Handshake)
1. **User Action:** Player clicks "Connect" on `JoinPanel`.
2. **EDT Offloading:** `MainFrame.connectClient()` spawns a background thread `Thread-ClientConnectWorker` so the Swing GUI does not freeze during socket I/O.
3. **Socket Handshake:**
   * Client instantiates `Socket` and connects to `host:port` with a 5000ms timeout.
   * Client creates `ObjectOutputStream` and flushes the stream header.
   * Client sends `Message(MessageType.JOIN_REQUEST, username, username)`.
4. **Server Reception (`GameServer` & `ClientHandler`):**
   * Server acceptor thread executes `serverSocket.accept()` and creates a new `ClientHandler`.
   * `ClientHandler` reads `JOIN_REQUEST`. It passes the username to `Lobby.addPlayer(id, username)`.
   * `Lobby` checks: Is game running? Is username already present (case-insensitive)? If duplicate, throws `LobbyException`.
   * If rejected: Server sends `JOIN_REJECT` and closes socket.
   * If accepted: Server sends `JOIN_ACCEPT` containing the player's `PlayerInfo`.
5. **State Broadcast:**
   * `GameServer.broadcastLobbyUpdate()` constructs a `LobbySnapshot` containing the full player list and settings, broadcasting it to all connected `ClientHandler` instances.
6. **Client UI Delivery:**
   * Client listener daemon thread reads `LOBBY_UPDATE`.
   * Dispatches via `SwingUtilities.invokeLater(() -> lobbyPanel.updateLobbyState(snapshot))`.
   * The JTable repaints on the EDT, showing the new player with "WAITING" status.

### Trace 2: "One Player Submits a Guess" (Authoritative Gameplay)
1. **User Action:** Player types `42` in `GamePanel.guessField` and presses `Enter`.
2. **Packet Transmission:**
   * `GameClient.send()` writes `Message(MessageType.GUESS_SUBMIT, "Alice", "42")` to the socket output stream under a synchronized lock.
3. **Server-Side Evaluation:**
   * `ClientHandler` receives `GUESS_SUBMIT` and forwards it to `RoundManager.submitGuess(playerId, "42")`.
   * `RoundManager` calculates elapsed round time: `elapsed = (currentTime - roundStartTime) / 1000.0`.
   * `RoundManager` invokes the active strategy polymorphically: `currentMode.evaluateGuess(playerId, "42", elapsed, solversCount)`.
   * Neither `RoundManager` nor `GameServer` uses any mode if/else checks!
4. **Feedback & Public Notification:**
   * Server sends a private `GUESS_FEEDBACK` message only to Alice (*"Too Low! (42 < Secret)"*).
   * Alice's `GamePanel` receives the message on the EDT and appends it to her private `feedbackListModel`.
5. **Solve Handling (When Guess is Correct):**
   * If the guess matches the secret: `feedback.isCorrect()` is true.
   * `RoundManager` marks Alice's `PlayerInfo` as solved and adds her to `roundSolvers`.
   * Server broadcasts `PLAYER_SOLVED` to everyone (*"Alice solved round 1 in 14.2s"*).
   * All clients update their opponent roster on the EDT.
   * If all active players have solved, `RoundManager.endRound()` is triggered automatically!

---

## 6. Self-Test Viva Questions with Answers

### Q1: What is the purpose of `serialVersionUID` in our `Message` class?
* **Answer (English):** `serialVersionUID` is a unique 64-bit identifier used during Java Object Serialization to verify that the sender and receiver have loaded classes that are binary-compatible. If the client and server compile classes with different versions, an `InvalidClassException` is thrown to prevent silent object corruption.
* **Hinglish:** *Serialization me sender aur receiver ke beech class structure match hona zaroori hai. `serialVersionUID` class ka version stamp hota hai. Agar client aur server ka version alag hoga toh Java turant error dega taaki corrupt data deserialize na ho.*

### Q2: Why must `ObjectOutputStream` be created and flushed before `ObjectInputStream` on both sides of a socket?
* **Answer (English):** When an `ObjectOutputStream` is created, it writes a 4-byte stream header (`STREAM_MAGIC` and `STREAM_VERSION`) to the socket. The `ObjectInputStream` constructor blocks until it reads this header. If both client and server construct `ObjectInputStream` first, both sides block forever waiting for the other to send the header, causing an immediate network deadlock.
* **Hinglish:** *Jab hum `ObjectOutputStream` banate hain toh woh socket me ek magic header bhejti hai, aur `ObjectInputStream` constructor us header ke bina aage nahi badhta. Agar dono taraf pehle input stream banayenge toh dono ek doosre ka wait karte reh jayenge aur application deadlock me phans jaayegi.*

### Q3: Why is our architecture strictly "Server-Authoritative"?
* **Answer (English):** In client-authoritative games, clients evaluate their own guesses or scores and notify the server. This makes cheating trivial via decompilation or memory injection. In our server-authoritative model, the secret numbers and words are stored exclusively in the server's private memory. The client only receives public clues (e.g. scrambled letters or numeric range) and sends raw guesses. The secret answer is never sent across the wire until the round has officially ended.
* **Hinglish:** *Server-Authoritative ka matlab hai ki game ka decision-maker sirf server hai. Secret word ya number client ke paas kabhi nahi jaata jab tak round khatam na ho. Client sirf player ka guess bhejta hai aur server decide karta hai sahi hai ya galat. Isse koi player code modify karke cheating nahi kar sakta.*

### Q4: How does `RoundManager` avoid using mode-specific `if/else` checks?
* **Answer (English):** By applying the **Strategy Design Pattern**. We defined an interface `GameMode` with common methods (`startRound`, `getPublicClue`, `evaluateGuess`, `getProgressiveHint`, `getSecretAnswer`). Both `NumberMode` and `WordMode` implement this contract. `RoundManager` holds a reference to `GameMode currentMode` and delegates all game operations polymorphically, adhering to the Open/Closed Principle.
* **Hinglish:** *Humne Strategy Design Pattern use kiya hai. Ek common interface `GameMode` banaya jise `NumberMode` aur `WordMode` implement karte hain. `RoundManager` ko ye janne ki zaroorat hi nahi padti ki mode konsa chal raha hai — woh bas `currentMode.evaluateGuess()` call karta hai aur Java runtime polymorphism ke through sahi class ka method execute kar deta hai.*

### Q5: What is the role of the heartbeat PING/PONG mechanism?
* **Answer (English):** Standard TCP sockets do not immediately notify an application if a remote machine abruptly loses power or disconnects from Wi-Fi without closing the socket cleanly. The server's `ScheduledExecutorService` sends periodic `PING` messages every 5 seconds. If a client fails to respond within 20 seconds, the server identifies the connection as dead, removes the player from the lobby, and informs all remaining players.
* **Hinglish:** *Agar koi player achanak laptop band kar de ya Wi-Fi toot jaaye, toh TCP socket turant disconnect report nahi karta. Isliye server har 5 second me `PING` bhejta hai. Agar 20 second tak response na aaye, toh server us dead connection ko clean-up kar deta hai taaki game atke na.*

### Q6: Why do we call `socket.setTcpNoDelay(true)`?
* **Answer (English):** By default, TCP sockets enable Nagle's algorithm, which buffers small outgoing packets in memory to combine them into larger packets before sending over the network. In a real-time multiplayer game where guesses and countdown ticks must be transmitted with zero latency, `setTcpNoDelay(true)` disables Nagle's buffering and forces immediate transmission of every packet.
* **Hinglish:** *By default TCP packets ko thoda hold karke combine karta hai (Nagle's Algorithm). Real-time multiplayer game me humein har guess aur timer tick turant deliver karna hota hai. `setTcpNoDelay(true)` buffer delay ko band karta hai aur instant packet transmission karta hai.*

### Q7: Why are all GUI changes inside `GameClient` listeners wrapped in `SwingUtilities.invokeLater`?
* **Answer (English):** Sockets run on background daemon threads (`Thread-ClientListener`). Swing GUI components (such as `JTable`, `JLabel`, `JList`) are not thread-safe and must only be modified by the Event Dispatch Thread (EDT). `SwingUtilities.invokeLater` posts a runnable task onto the AWT event queue, ensuring that all UI updates occur safely on the EDT without risking GUI corruption or race conditions.
* **Hinglish:** *Network packets background thread pe aate hain. Agar hum background thread se seedhe Swing UI ko update karenge toh screen crash ya flicker ho sakti hai. `SwingUtilities.invokeLater` us update ko EDT queue me schedule karta hai jo safe aur thread-safe hai.*

### Q8: How does `NetUtil` find the true LAN IP instead of returning `127.0.0.1`?
* **Answer (English):** `NetUtil` uses `NetworkInterface.getNetworkInterfaces()` to enumerate all physical and virtual network adapters on the computer. It filters out down interfaces, loopback interfaces (`127.0.0.1`), and common virtual adapters (like VirtualBox, VMware, or WSL) to pinpoint the active physical site-local IPv4 address (e.g. `192.168.x.x`).
* **Hinglish:** *Computer me loopback (127.0.0.1) ke alawa VirtualBox ya WSL ke fake adapters bhi hote hain. `NetUtil` sabhi network adapters ko scan karta hai aur loopback aur virtual adapters ko filter karke asli Wi-Fi/LAN IPv4 address nikalta hai taaki doosre computer connect ho sakein.*
