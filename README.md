# GuessQuest — LAN Multiplayer Number and Word Game

[![Java](https://img.shields.io/badge/Java-21%20LTS-0F2A3D?style=for-the-badge&logo=openjdk&logoColor=B6F23C)](https://adoptium.net/)
[![Platform](https://img.shields.io/badge/Platform-Windows-0F2A3D?style=for-the-badge&logo=windows&logoColor=F5FAFF)](https://microsoft.com)
[![Architecture](https://img.shields.io/badge/Architecture-Server--Authoritative-0F2A3D?style=for-the-badge&logoColor=B6F23C)]()
[![Packaging](https://img.shields.io/badge/Packaging-jpackage%20%7C%20WiX-0F2A3D?style=for-the-badge&logoColor=B6F23C)]()

**College Java Project (Section C)**  
**Project No:** Project 9 — Multiplayer Number/Word Game  
**Author / Roll No:** 294 (Individual Project)  
**Review Dates:** 18–19 Nov 2026  
**Technology Stack:** Pure Java 21 LTS (Swing/AWT, Multithreading, TCP Sockets, Object Serialization). Zero 3rd-party dependencies.

---

## 1. Project Overview & Deliverables

GuessQuest is an enterprise-grade desktop LAN multiplayer game designed and implemented in 100% pure Java 21 LTS with zero external libraries.

### Key Game Features:
1. **Guess the Number Mode:** Dynamic range selection (1-100 or custom), real-time directional feedback (*HIGHER*, *LOWER*, *CORRECT*), solve elapsed time tracking.
2. **Guess the Word Mode:** 75+ categorized words loaded from `data/words.txt` across Science, Technology, Geography, Animals, and Sports. Displays category, word length, scrambled anagram, and progressive letter reveals after 3 incorrect guesses.
3. **Multiplayer Lobby & Host Moderation:** Live roster, ready toggles, min-2-player requirement, host configuration dashboard, live server log, and player kicking.
4. **Scoring & Leaderboard Engine:** Solve-order placement points (100, 70, 50, 30, 10), remaining-time speed bonus, 3-tier tie-breaking rules, and celebratory Winner podium.
5. **Persistence & Serialization:** Match history saved to `%APPDATA%\GuessQuest\match_history.csv`; binary serialization of high scores via `all_time_top_scores.dat`; user preferences saved via `settings.properties`.
6. **Native Windows Packaging:** Standalone executable JAR, portable application image with embedded minimal JRE, and single-file Windows installer (`GuessQuest-1.0.0.exe`) generated via `jpackage` and WiX Toolset.

---

## 2. Directory Structure

```text
GuessQuest/
├── .gitignore                      # Ignores build artifacts and temporary files
├── README.md                       # Master project guide & architecture manual
├── INSTALL.md                      # Packaging and Windows installer setup guide
├── build.bat                       # Compiles code, runs IconGenerator, copies resources
├── run.bat                         # Launches Main on Java 21
├── test.bat                        # Executes automated test suite
├── clean.bat                       # Deletes out/ and temporary build files
├── package.bat                     # Creates JAR, app-image, and Windows .exe installer
│
├── data/
│   └── words.txt                   # Word database (category,WORD format; 75 entries)
│
├── resources/
│   ├── branding/                   # guessquest.ico, logo.png, multi-res PNG icons
│   └── icons/                      # Mirrored icon assets
│
├── tools/
│   └── IconGenerator.java          # Java2D generator for PNGs and binary .ico
│
├── docs/
│   ├── ARCHITECTURE.md             # Thread diagrams, socket protocol, design decisions
│   ├── CODE_WALKTHROUGH.md         # Class walkthrough in message travel order
│   ├── JAVA_CONCEPTS_MAP.md        # Syllabus mapping (OOP, I/O, Sockets, EDT) + 30s viva answers
│   ├── VIVA_QA.md                  # 42 in-depth viva questions & answers (English + Hinglish)
│   ├── DEMO_SCRIPT.md              # 10-minute presentation guide + network fallback plan
│   └── TESTING.md                  # Comprehensive manual & automated test matrix
│
├── src/
│   └── com/
│       └── guessquest/
│           ├── app/                # Main entry point (Swing EDT dispatch, global uncaught handler)
│           ├── common/             # Message, MessageType, PlayerInfo, GameSettings, Clues
│           ├── server/             # GameServer, ClientHandler, Lobby, LobbyException
│           ├── client/             # GameClient, ConnectionException
│           ├── game/               # GameMode, NumberMode, WordMode, RoundManager, ScoreCalculator, Leaderboard
│           ├── persistence/        # SettingsStore, HistoryStore (%APPDATA%\GuessQuest)
│           ├── ui/                 # MainFrame, Theme, StartPanel, HostDashboard, Lobby, Game, Winner, Dialogs
│           └── util/               # NetUtil (LAN IPv4 discovery), Validator, AppLogger
│
├── test/
│   └── com/guessquest/test/        # Plain-Java test suite (8 test suites, zero third-party libs)
│
├── out/
│   ├── classes/                    # Compiled .class files and synced runtime resources
│   └── GuessQuest.jar              # Standalone executable JAR with manifest
│
└── installer/
    ├── app-image/                  # Standalone portable application (embedded stripped JRE)
    └── GuessQuest-1.0.0.exe        # Single-file Windows Installer (via WiX)
```

---

## 3. Quick Start Commands (Command Prompt)

### 1. Build the Project
```cmd
build.bat
```
Generates custom branding icons, compiles all Java 21 source classes, and copies data files to `out\classes\`.

### 2. Run Automated Test Suite
```cmd
test.bat
```
Executes all 8 test suites (`ScoreCalculatorTest`, `LeaderboardTest`, `NumberModeTest`, `WordModeTest`, `ValidatorTest`, `WordRepositoryTest`, `PersistenceTest`, `NetworkLobbyIntegrationTest`).

### 3. Launch the Application
```cmd
run.bat
```
Launches GuessQuest on the Event Dispatch Thread with high-DPI scaling and custom theme.

### 4. Build Standalone Installer & Portable App
```cmd
package.bat
```
Packages `out\GuessQuest.jar`, produces the portable executable `installer\app-image\GuessQuest\GuessQuest.exe` with bundled minimal Java runtime, and builds `installer\GuessQuest-1.0.0.exe` if WiX Toolset is installed.

---

## 4. Multi-Instance Local Testing (1 Computer)

1. **Host Server:** Run `run.bat`, click **Host Game**, keep port `5294`, click **Launch Server**. Join lobby as `Host_294`.
2. **Player 2:** In a second Command Prompt, run `run.bat`, click **Join Game**, enter username `Player_Bob`, server IP `127.0.0.1`, port `5294`, click **Connect**.
3. **Ready Up & Start:** Toggle "Ready" on both windows. Host clicks **Start Game**.
4. Both windows transition into the real-time guessing arena!

---

## 5. Review & Viva Documentation Map

| Document | Purpose |
| :--- | :--- |
| **[`INSTALL.md`](INSTALL.md)** | Step-by-step installation, WiX setup, and post-install verification checklist. |
| **[`docs/CODE_WALKTHROUGH.md`](docs/CODE_WALKTHROUGH.md)** | Traces every class in the exact order a network message travels. |
| **[`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)** | Concurrency thread models, socket message table, and architectural rationales. |
| **[`docs/JAVA_CONCEPTS_MAP.md`](docs/JAVA_CONCEPTS_MAP.md)** | University syllabus mapping (OOP, Threads, Sockets, I/O) with 30-second viva answers. |
| **[`docs/VIVA_QA.md`](docs/VIVA_QA.md)** | 42 in-depth questions and answers in English and Hinglish. |
| **[`docs/DEMO_SCRIPT.md`](docs/DEMO_SCRIPT.md)** | 10-minute demo script for examiners + Wi-Fi client isolation fallback plan. |
| **[`docs/TESTING.md`](docs/TESTING.md)** | Manual and automated test cases and verification results. |
