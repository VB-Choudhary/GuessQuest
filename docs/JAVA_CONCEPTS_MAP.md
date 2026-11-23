# GuessQuest — Java Concepts Viva Mapping

**Project:** Multiplayer Number and Word Game (Project 9)  
**Author:** Roll No: 294, Section C  
**Review Dates:** 18–19 Nov 2026  
**Language:** Java 21 (LTS) Standard Library Only  

This document maps the core Java syllabus topics required by university evaluators directly to the exact classes, interfaces, and methods in GuessQuest. Use the **30-Second Viva Answer** during your oral defense.

---

## 1. Object-Oriented Programming (OOP)

### Encapsulation
- **Exact Classes:** `com.guessquest.common.PlayerInfo`, `com.guessquest.common.GameSettings`, `com.guessquest.game.PlayerScore`.
- **Implementation:** Private fields (`private final String username`, `private int totalScore`), exposed solely through getters and defensive setters with validation.
- **30-Second Viva Answer:**  
  *"We protect internal state using private member variables. For example, `PlayerScore` keeps points and solve times private, allowing updates only through controlled methods like `recordSolve()`. This ensures no other class can corrupt or directly manipulate game statistics."*

### Inheritance & Polymorphism
- **Exact Classes:** `com.guessquest.ui.StartPanel`, `HostSetupPanel`, `GamePanel` extending `javax.swing.JPanel`.
- **Implementation:** Subclasses inherit Swing layout and component hierarchies, overriding methods like `paintComponent(Graphics g)` to provide custom anti-aliased gradient painting.
- **30-Second Viva Answer:**  
  *"All custom UI screens inherit from `JPanel`. By overriding `paintComponent()`, we apply custom Java2D rendering (such as subtle background gradients) polymorphically while retaining standard Swing container behavior."*

### Abstraction & Interfaces (Strategy Design Pattern)
- **Exact Classes:** `com.guessquest.game.GameMode` (interface), implemented by `NumberMode` and `WordMode`.
- **Implementation:**
  ```java
  public interface GameMode {
      String getModeName();
      RoundClue generateRound(GameSettings settings);
      GuessFeedback evaluateGuess(String guess, String secret);
      boolean isSolved(String guess, String secret);
  }
  ```
- **30-Second Viva Answer:**  
  *"We use the Strategy Pattern via the `GameMode` interface. The `RoundManager` interacts exclusively with the abstract interface methods. Whether the round is Number Mode or Word Mode, the server evaluates guesses polymorphically without needing messy `if-else` type-checking."*  
  *(Hinglish: Server ko farak nahi padta mode kaunsa hai, interface ke through dynamic dispatch hoti hai.)*

---

## 2. Exception Handling

- **Exact Classes:**  
  - Custom checked/unchecked hierarchies: `GuessQuestException`, `ConnectionException`, `LobbyException`.  
  - Utility validation: `com.guessquest.util.Validator`.  
  - Global resilience: `com.guessquest.ui.ErrorDialogs`, `Main.java` (UncaughtExceptionHandler).
- **Implementation:**
  - Try-with-resources used across all I/O operations (`InputStream`, `Socket`, `BufferedReader`) for automatic resource deallocation.
  - Granular catch blocks separating `SocketTimeoutException`, `UnknownHostException`, and general `IOException`.
  - Global `Thread.setDefaultUncaughtExceptionHandler()` logging unhandled exceptions to `%APPDATA%\GuessQuest\guessquest.log.0` and displaying a friendly modal without crashing the JVM.
- **30-Second Viva Answer:**  
  *"We use custom domain exceptions like `ConnectionException` to encapsulate low-level socket failures. All I/O uses try-with-resources to guarantee zero memory or file-descriptor leaks. Furthermore, a global uncaught exception handler intercepts unexpected errors and shows user-friendly dialogs rather than dropping stack traces onto users."*

---

## 3. Collections Framework

- **Exact Classes:** `com.guessquest.server.GameServer`, `com.guessquest.server.Lobby`, `com.guessquest.game.Leaderboard`.
- **Implementation:**
  - `ConcurrentHashMap<String, ClientHandler>`: Stores active connected players by unique username for lock-free, concurrent client lookup and messaging.
  - `CopyOnWriteArrayList<ClientListener>`: Observer pattern for thread-safe listener registrations.
  - `List<PlayerScore>` sorted via `Comparator.comparingInt(PlayerScore::getTotalScore).reversed()` for dynamic ranking.
  - `HashSet<String>` / `LinkedHashSet<String>`: Tracks round solve order while preventing duplicate solves.
- **30-Second Viva Answer:**  
  *"We choose collection types based on thread safety and performance. Active client connections use `ConcurrentHashMap` for fast, thread-safe concurrent reads and writes. Leaderboards use `ArrayList` sorted with custom lambda `Comparator`s that implement our 3-tier tie-breaking rules."*

---

## 4. Multithreading & Concurrency

- **Exact Classes:** `com.guessquest.server.GameServer`, `ClientHandler`, `GameClient`, `RoundManager`.
- **Implementation:**
  - **Thread-per-client model**: Each incoming TCP connection is assigned its own `ClientHandler` thread blocked on `readObject()`.
  - **Single-Thread Scheduled Executor**: `Executors.newSingleThreadScheduledExecutor()` handles round countdowns cleanly without `Thread.sleep()`.
  - **Synchronization**: `synchronized (outLock)` blocks prevent stream interleaving on `ObjectOutputStream`.
  - **Swing Concurrency**: Background network listener delegates all UI updates to Swing's Event Dispatch Thread via `SwingUtilities.invokeLater()`.
- **30-Second Viva Answer:**  
  *"We implement a thread-per-client architecture where each player has a dedicated background handler thread. Round timers run on a `ScheduledExecutorService`. Because Swing is not thread-safe, network callbacks strictly use `SwingUtilities.invokeLater()` to post UI modifications back to the Event Dispatch Thread, preventing deadlocks and GUI freezing."*  
  *(Hinglish: Background network thread UI ko directly touch nahi karta, invokeLater se EDT ko handoff hota hai.)*

---

## 5. File Handling & I/O

- **Exact Classes:** `com.guessquest.persistence.SettingsStore`, `HistoryStore`, `WordRepository`.
- **Implementation:**
  - `java.nio.file.Files`, `Paths`, `BufferedReader`, `BufferedWriter`, `StandardOpenOption.APPEND`.
  - User-specific files stored in `System.getenv("APPDATA") + "\\GuessQuest"`.
  - Embedded resource reading via `Class.getResourceAsStream("/data/words.txt")` with automatic extraction fallback.
- **30-Second Viva Answer:**  
  *"File handling manages application configuration, the offline dictionary, and game logs. We target `%APPDATA%\GuessQuest` using NIO `Files` and buffered streams. If the app is run from a read-only directory or installed under Program Files, user preferences and match history are saved without permission errors."*

---

## 6. Object Serialization

- **Exact Classes:** `com.guessquest.common.Message`, `MessageType`, `PlayerInfo`, `RoundClue`, `GuessFeedback`, `RoundEndInfo`, `MatchResult`.
- **Implementation:**
  - Objects implement `java.io.Serializable`.
  - Explicit `serialVersionUID = 1L` declared on all serializable classes to avoid compatibility errors across different JDK builds.
  - Network transmission via `ObjectOutputStream.writeObject()` and `ObjectInputStream.readObject()`.
  - Binary persistence of high scores in `HistoryStore.saveTopScoresSerialized()`.
- **30-Second Viva Answer:**  
  *"We utilize Java Serialization for both network communication and binary persistence. Network packets are instances of `Message` transmitted over `ObjectOutputStream`. We define `serialVersionUID` explicitly so the JVM can safely verify class compatibility between client and server."*

---

## 7. Socket Programming (TCP/IP)

- **Exact Classes:** `com.guessquest.server.GameServer`, `com.guessquest.client.GameClient`.
- **Implementation:**
  - Server: `java.net.ServerSocket` bound to configurable port (default `5294`).
  - Client: `java.net.Socket` connecting with a 5000ms timeout (`socket.connect(new InetSocketAddress(host, port), 5000)`).
  - Socket options: `setTcpNoDelay(true)` to disable Nagle's algorithm for instant game responsiveness, and `setSoTimeout(30000)` for heartbeat monitoring.
- **30-Second Viva Answer:**  
  *"Networking relies on standard Java TCP sockets (`ServerSocket` on server, `Socket` on client). We enable `TcpNoDelay` to disable Nagle's algorithm so guesses and timer clues transmit without buffering delays. Connection timeouts prevent the client UI from hanging indefinitely if a server IP is unreachable."*
