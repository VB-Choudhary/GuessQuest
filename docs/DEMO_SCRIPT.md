# GuessQuest — 10-Minute Project Review & Demo Script

**Project:** LAN Multiplayer Number and Word Game (Project 9)  
**Author:** Roll No: 294, Section C  
**Review Dates:** 18–19 Nov 2026  
**Evaluator Target:** 10-Minute High-Impact Demonstration & Viva Presentation  

---

## 1. Demo Timeline Summary (10 Minutes)

| Time | Phase | Focus |
| :--- | :--- | :--- |
| **0:00 - 1:30** | Introduction & Architecture | Project scope, Java 21, Server-Authoritative design, custom branding. |
| **1:30 - 3:00** | Installation & Native Executable | Show `GuessQuest.exe` running from Start Menu / portable bundle with embedded JRE. |
| **3:00 - 5:00** | Host Setup & Lobby Mechanics | Host binds to port 5294, Player 2 joins via LAN IP, real-time ready status. |
| **5:00 - 7:00** | Live Gameplay (Number & Word) | Number Mode higher/lower feedback, Word Mode scrambled hints, live countdown. |
| **7:00 - 8:30** | Scoring, Tie-Breaking & Winner | ScoreCalculator points, speed bonus, Winner podium, Play Again. |
| **8:30 - 9:30** | File Persistence & Serialization | Inspecting `%APPDATA%\GuessQuest` (`match_history.csv`, serialized `.dat`, logs). |
| **9:30 - 10:00**| Q&A / Code Defense | Answering evaluator questions using Java Concepts map. |

---

## 2. Step-by-Step Demonstration Script

### Minute 0:00 - 1:30: Introduction & Overview
- **Action:** Open the GuessQuest main screen on Laptop 1.
- **What to Say to Evaluators:**
  > *"Good morning, Professors. I am presenting Project 9: 'GuessQuest', an individual project (Roll No. 294).  
  > GuessQuest is a real-time LAN multiplayer game engineered in 100% pure Java 21 LTS with zero external libraries or third-party frameworks.  
  > The system implements a Server-Authoritative architecture over raw TCP sockets, featuring custom Swing UI with our unique deep teal (`#0F2A3D`) and neon lime (`#B6F23C`) color palette, custom Java2D vector icons, and an embedded runtime Windows installer."*

---

### Minute 1:30 - 3:00: Showcase the Native Windows Application
- **Action:** Show the Desktop shortcut and Start Menu entry for "GuessQuest", then open the installation folder or `installer\app-image\GuessQuest\GuessQuest.exe`.
- **What to Say to Evaluators:**
  > *"As required by the project specifications, GuessQuest is not merely demonstrated inside an IDE. We packaged it into a standalone Windows executable with its own custom Glowing Compass Question-Mark icon using JDK 21's `jpackage`.  
  > Notice that it embeds a stripped modular Java runtime containing only `java.base`, `java.desktop`, and `java.logging`, so it runs on any Windows PC without requiring Java to be pre-installed."*

---

### Minute 3:00 - 5:00: Network Setup & Lobby Demonstration
- **Action (Laptop 1 / Host):**
  1. Click **Host Game**.
  2. The screen displays the detected LAN IPv4 (e.g. `192.168.1.15`) and Port `5294`.
  3. Enter Host Username: `Alex_Host` and click **Start Server**.
- **Action (Laptop 2 or Instance 2 on same PC):**
  1. Launch second GuessQuest instance.
  2. Click **Join Game**.
  3. Enter Username `Sam_Player`, Server IP `192.168.1.15` (or `127.0.0.1`), Port `5294`. Click **Connect**.
- **What to Say to Evaluators:**
  > *"Notice how the Host dashboard instantly detects the connection over TCP sockets. In the Lobby, both players have their own ready toggles.  
  > The Host cannot start the game until the minimum player count (2 players) is met and all players are marked 'Ready'. If someone is disruptive, the host has a live 'Kick' feature."*
- **Action:** Toggle Ready on both instances. Host clicks **Start Game**.

---

### Minute 5:00 - 7:00: Live Gameplay (Both Modes)

#### Round 1: Guess the Number
- **Action:**
  1. The game displays the clue (e.g., `Range: 1 to 100`).
  2. Player 1 types `50`. Immediate private feedback displays: `LOWER (Try a smaller number)`.
  3. Player 2 types `25`. Feedback displays: `HIGHER (Try a larger number)`.
  4. Player 1 submits the correct number (`37`). UI flashes `CORRECT! Solved in 8 seconds!`.
  5. Player 2's screen displays a notice: `Alex_Host solved the puzzle! Keep trying!`.
- **What to Say to Evaluators:**
  > *"Notice that Player 1 gets immediate private feedback, while other players only see that Player 1 has solved without the secret answer being leaked.  
  > This proves the game is strictly Server-Authoritative: the secret number stays exclusively in the server's memory until the round timer expires or all players finish."*

#### Round 2: Guess the Word
- **Action:**
  1. The game transitions automatically to Word Mode.
  2. Clue displays Category: `TECHNOLOGY`, Scrambled: `T H N O Y P`, Length: `6 letters`.
  3. Submit an incorrect guess (`LAPTOP`). Shows `INCORRECT`. After 3 attempts, a progressive letter hint reveals: `P _ _ H O N`.
  4. Submit `PYTHON`. Clue flashes solved!
- **What to Say to Evaluators:**
  > *"We used the Strategy Pattern for game modes. The `RoundManager` interacts solely with the `GameMode` interface, executing `evaluateGuess()` polymorphically. In Word Mode, progressive clues unlock automatically to assist struggling players."*

---

### Minute 7:00 - 8:30: Scoring, Ranking & Winner Ceremony
- **Action:** The match concludes after configured rounds. The `WinnerPanel` renders podium standings.
- **What to Say to Evaluators:**
  > *"Our scoring engine (`ScoreCalculator`) awards 100, 70, 50, 30, and 10 points based on solve order, plus a speed bonus of 2 points per remaining second.  
  > Tie-breaking is governed by a 3-tier hierarchy: total points first, rounds won second, and lowest total solve time third.  
  > From here, the host can click 'Play Again' to start a new match with the same connected players, or 'New Game' to return to lobby configuration."*

---

### Minute 8:30 - 9:30: File Handling & Serialization Proof
- **Action:** Press `Win + R`, type `%APPDATA%\GuessQuest`, and press Enter.
- **Show Evaluators:**
  1. `match_history.csv`: Open in Notepad to show timestamped match records.
  2. `all_time_top_scores.dat`: Highlight the binary serialized file demonstrating Java Object Serialization.
  3. `guessquest.log.0`: Show rolling diagnostic logs.
- **What to Say to Evaluators:**
  > *"We write all persistent data to `%APPDATA%\GuessQuest` rather than `Program Files` to comply with Windows security guidelines and avoid file permission errors.  
  > We implemented dual persistence: human-readable CSV logging for match history and binary Java Object Serialization (`ObjectOutputStream`) for caching all-time top scores."*

---

## 3. Network Contingency & Fallback Plan

During in-person college lab evaluations, college Wi-Fi routers often have **Client Isolation** enabled, which prevents two laptops from communicating directly over the Wi-Fi LAN.

### Plan A: University / Home Wi-Fi LAN
- Check Host IP via `NetUtil` on the Host Setup screen.
- Player 2 connects to that IP and port `5294`.

### Plan B (Primary Contingency): Mobile Hotspot
- If college Wi-Fi blocks port 5294 or has client isolation:
  1. Turn on Mobile Hotspot on your smartphone (no internet data required, only local routing).
  2. Connect both laptops to the phone's Hotspot.
  3. Note the new IP (e.g. `192.168.43.x`) and connect.

### Plan C (Bulletproof Zero-Hardware Contingency): Loopback on One Laptop
- If only one laptop is available at the viva table:
  1. Launch Instance 1: Click **Host Game**, port `5294`, username `Prof_Host`.
  2. Launch Instance 2 (via Desktop icon or `run.bat`): Click **Join Game**, IP `127.0.0.1` (localhost), port `5294`, username `Student_Guest`.
  3. Arrange the two windows side-by-side on your screen.
  4. Full TCP networking runs 100% authentically through the Windows loopback network stack!
