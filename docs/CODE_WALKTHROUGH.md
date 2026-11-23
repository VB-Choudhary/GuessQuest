# GuessQuest - Code Walkthrough & Lifecycle Guide

**Project:** LAN Multiplayer Number and Word Game (Project 9)  
**Author:** Roll No: 294, Section C  
**Target:** Oral Viva Examination & Source Code Defense  

---

## 1. Overview of the Message Lifecycle

In GuessQuest, every interaction (joining a lobby, toggling ready, submitting a guess, advancing rounds, displaying winners) follows a **Strict Client-Server Message Pipeline**. The architecture is **Server-Authoritative**, meaning clients are "dumb terminals" that display UI and take user input, while the server holds all secret answers, validates every move, runs the game timer, and calculates all scores.

```
+-----------------------------------------------------------------------------------+
|                              CLIENT-SIDE (Player A)                               |
|                                                                                   |
|  [Swing EDT]                                       [Client Network Thread]        |
|  User types guess in GamePanel                     GameClient.send(msg)           |
|  Action listener triggers                          Synchronized ObjectOutputStream|
+------------------------------------------+----------------------------------------+
                                           | TCP Socket (Port 5294)
                                           v
+-----------------------------------------------------------------------------------+
|                                SERVER-SIDE                                        |
|                                                                                   |
|  [ClientHandler-PlayerA Thread]                    [Server Core Engine]           |
|  ObjectInputStream.readObject()                    GameServer.handleMessage()     |
|         |                                                 |                       |
|         v                                                 v                       |
|  [RoundManager Engine]   <-------------->          [Strategy Pattern]             |
|  Thread-safe state update                          NumberMode / WordMode          |
|  ScoreCalculator & Leaderboard                     Secret evaluation              |
|         |                                                                         |
|         v                                                                         |
|  ConcurrentHashMap<String, ClientHandler> clients                                 |
|  - Private feedback -> Player A ClientHandler.sendMessage()                       |
|  - Public solve event -> Broadcast to all other ClientHandlers                    |
+------------------------------------------+----------------------------------------+
                                           | TCP Sockets
                                           v
+-----------------------------------------------------------------------------------+
|                        CLIENTS (Player A, Player B, ...)                          |
|                                                                                   |
|  [GameClient.Listener Thread]                      [Swing EDT]                    |
|  ObjectInputStream.readObject()                    SwingUtilities.invokeLater()   |
|         |                                                 |                       |
|         +-------------------------------------------------> GamePanel updates UI  |
+-----------------------------------------------------------------------------------+
```

---

## 2. Step-by-Step Code Walkthrough (Message Path Order)

### Stage 1: UI Trigger on the Event Dispatch Thread (EDT)
- **`com.guessquest.ui.MainFrame`**: The root `JFrame`. Uses `CardLayout` to swap panels cleanly (`START`, `HOST_SETUP`, `JOIN`, `HOST_DASHBOARD`, `LOBBY`, `GAME`, `WINNER`).
- **`com.guessquest.ui.GamePanel`**: Captures user input when the player presses Enter or clicks "Submit Guess".
  - Verifies the guess field is non-empty.
  - Calls `client.send(new Message(MessageType.GUESS_SUBMIT, client.getUsername(), guessText))`.
  - Clears the text box immediately for the next guess.

### Stage 2: Client Network Dispatch
- **`com.guessquest.client.GameClient`**:
  - Encapsulates the TCP `java.net.Socket`.
  - **`send(Message message)` Method**:
    ```java
    public synchronized void send(Message message) throws IOException {
        outStream.writeObject(message);
        outStream.flush();
    }
    ```
    *Viva Explanation:* The method is `synchronized` so that if two threads (e.g., a background heartbeat ping and a user guess) attempt to send simultaneously, their byte streams will not corrupt each other.

### Stage 3: Wire Transfer & Serialization
- **`com.guessquest.common.Message`**:
  - Implements `java.io.Serializable`.
  - Defines `private static final long serialVersionUID = 1L;` to prevent `InvalidClassException` across different JVM runtime executions.
  - Fields: `type` (`MessageType`), `sender` (`String`), `payload` (`Serializable`), `timestamp` (`long`).

### Stage 4: Server Socket Ingestion
- **`com.guessquest.server.GameServer`**:
  - Spawns an `acceptLoopThread` listening on `ServerSocket(port)`.
  - When `serverSocket.accept()` returns a connected socket, it wraps it in a new `ClientHandler` instance and starts its thread.
- **`com.guessquest.server.ClientHandler`**:
  - Implements `Runnable`. Runs in its own thread (`Thread.ofPlatform().name("ClientHandler-" + username)`).
  - Continuous loop:
    ```java
    while (running && !isInterrupted()) {
        Message msg = (Message) inStream.readObject();
        server.handleMessage(this, msg);
    }
    ```

### Stage 5: Server Message Routing & Authentication
- **`com.guessquest.server.GameServer.handleMessage(ClientHandler handler, Message message)`**:
  - Switches on `message.getType()`:
    - `LOGIN_REQUEST`: Checks case-insensitive name uniqueness against `ConcurrentHashMap<String, ClientHandler> clients`. If unique, accepts and announces `PLAYER_JOINED`.
    - `TOGGLE_READY`: Updates `Lobby.setPlayerReady(username, ready)`.
    - `START_GAME`: Validates sender is Host and `Lobby.canStartGame()` is true (min 2 players, all ready). Spawns `RoundManager`.
    - `GUESS_SUBMIT`: Forwards to `RoundManager.handleGuess(username, guess)`.

### Stage 6: Game Logic & Strategy Evaluation
- **`com.guessquest.game.RoundManager`**:
  - Manages the active round lifecycle, countdown timer (`ScheduledExecutorService`), solve order, and scoring.
- **`com.guessquest.game.GameMode` Strategy**:
  - If **Number Mode** (`NumberMode.java`): Parses integer; compares against `secretNumber`. Returns `HIGHER`, `LOWER`, or `CORRECT`.
  - If **Word Mode** (`WordMode.java`): Compares trimmed, lowercase guess against `secretWord`. On incorrect guess, checks if 3 incorrect attempts reached to reveal an unrevealed letter in `progressiveClue`.
- **`com.guessquest.game.ScoreCalculator`**:
  - If correct: Computes base placement points (1st: 100, 2nd: 70, 3rd: 50, 4th: 30, subsequent: 10) + remaining time bonus `(remainingSeconds * 2)`.
- **`com.guessquest.game.Leaderboard`**:
  - Thread-safe ranking store. Sorts `PlayerScore` using a 3-tier tie-breaking comparator:
    1. Highest Total Score
    2. Most Rounds Won
    3. Lowest Cumulative Solve Time

### Stage 7: Server Response Delivery
- Private feedback (`MessageType.GUESS_FEEDBACK`) is sent solely to the guesser:
  ```java
  handler.sendMessage(new Message(MessageType.GUESS_FEEDBACK, "SERVER", feedback));
  ```
- Public solve event (`MessageType.PLAYER_SOLVED`) is broadcast to everyone else without revealing the secret:
  ```java
  server.broadcastExcept(handler.getUsername(), new Message(MessageType.PLAYER_SOLVED, "SERVER", username));
  ```
- If all players have solved or timer hits 0:
  `RoundManager.endRound()` broadcasts `MessageType.ROUND_END` carrying `RoundEndInfo` (revealing the secret answer, round standings, and updated leaderboard).

### Stage 8: Client Listener Ingestion & Thread Handoff
- **`com.guessquest.client.GameClient$ListenerThread`**:
  - Receives the `Message` from the server via `inStream.readObject()`.
  - **Thread Handoff to Swing EDT**:
    ```java
    SwingUtilities.invokeLater(() -> {
        for (ClientListener listener : listeners) {
            listener.onMessageReceived(msg);
        }
    });
    ```
  - *Viva Explanation:* Networking runs on background daemon threads. Java Swing components are strictly **NOT thread-safe**. Directly updating UI from a network thread causes race conditions and UI corruption. `SwingUtilities.invokeLater()` schedules the UI update task onto Swing's Event Dispatch Thread.

### Stage 9: UI Rendering
- `GamePanel.onMessageReceived()`:
  - If `GUESS_FEEDBACK`: Adds clue badge ("HIGHER", "LOWER", "CORRECT!") to the private guess history log.
  - If `PLAYER_SOLVED`: Updates competitor status indicators ("Bob solved!").
  - If `ROUND_END`: Displays the round summary overlay, shows the actual secret answer, updates live scoreboard, and counts down to next round.

---

## 3. Persistence & File Flow

1. **`com.guessquest.persistence.SettingsStore`**:
   - Stores user preferences (`lastUsername`, `lastIp`, `lastPort`) in `%APPDATA%\GuessQuest\settings.properties` using standard `java.util.Properties`.
2. **`com.guessquest.persistence.HistoryStore`**:
   - **CSV Logging**: Appends every finished game match to `%APPDATA%\GuessQuest\match_history.csv` (`Date, Mode, TotalRounds, PlayerCount, Winner, Scores`).
   - **Object Serialization**: Serializes all-time cumulative high scores to `%APPDATA%\GuessQuest\all_time_top_scores.dat` using `ObjectOutputStream`.
3. **`com.guessquest.game.WordRepository`**:
   - First looks in `%APPDATA%\GuessQuest\words.txt`.
   - If missing, automatically extracts the embedded dictionary from JAR resources (`/data/words.txt`).
   - If file system fails, loads an in-memory fallback list of 60+ categorized words.
