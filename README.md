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

## 1. Project Overview & Phase 1 Scope

GuessQuest is a desktop multiplayer game featuring two distinct gaming modes:
1. **Guess the Number:** Server generates secret numeric values; players compete in real-time with feedback clues (Higher / Lower / Warm / Cold).
2. **Guess the Word:** Word puzzle mystery with length clues and gradual letter reveals.

### Phase 1 Focus (Setup & User Interface Look):
* Complete enterprise folder structure (`src/`, `resources/`, `tools/`, `test/`, `docs/`, `out/`).
* Windows batch scripts (`build.bat`, `run.bat`, `clean.bat`) with automatic Java 21 compiler validation.
* Pure Java 2D icon engine (`tools/IconGenerator.java`) creating brand assets and a binary multi-resolution Windows `guessquest.ico` without external tools.
* Custom Swing UI Design System (`ui/Theme.java`) using the **Deep Teal (`#0F2A3D`)**, **Neon Lime (`#B6F23C`)**, and **Crisp White (`#F5FAFF`)** brand palette.
* Multi-screen navigation with `CardLayout` (`MainFrame.java`, `StartPanel.java`, `HostSetupPanel.java`, `JoinPanel.java`, `AboutDialog.java`).
* Comprehensive validation engine (`Validator.java`) enforcing strict handle, host, and port constraints.

---

## 2. Directory Layout

```text
GuessQuest/
├── .gitignore                      # Ignores build artifacts and temporary files
├── README.md                       # Complete guide, project manual, and viva notes
├── build.bat                       # Compiles code, runs IconGenerator, copies resources
├── run.bat                         # Launches Main on Java 21
├── clean.bat                       # Deletes out/ and temporary build files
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
│           ├── common/             # (Phase 2) Shared protocol models & packets
│           ├── server/             # (Phase 2) Server socket listener & lobby engine
│           ├── client/             # (Phase 2) TCP client connection handler
│           ├── game/               # (Phase 2) Game rules (Number & Word modes)
│           ├── ui/
│           │   ├── Theme.java      # Color constants, fonts, custom button/card factories
│           │   ├── MainFrame.java  # Top-level window with CardLayout & icon ladder
│           │   ├── StartPanel.java # Main landing screen
│           │   ├── HostSetupPanel.java # Host server configuration (Port 5294)
│           │   ├── JoinPanel.java  # Client connection screen (Handle, Host, Port)
│           │   └── AboutDialog.java# Project 9 & Roll 294 About modal dialog
│           ├── persistence/        # (Phase 3) %APPDATA%\GuessQuest leaderboard storage
│           └── util/
│               └── Validator.java  # Input validation rules (Username, Host, Port)
│
├── test/
│   └── ValidatorTest.java          # Unit verification harness
├── docs/
│   └── ARCHITECTURE.md             # System design specifications
└── out/
    └── classes/                    # Compiled .class files & runtime classpath resources
```

---

## 3. How to Build & Run (Windows Command Prompt)

### Step 1: Open Windows Command Prompt
Press `Win + R`, type `cmd`, and press `Enter`.  
Navigate to your project directory:
```cmd
cd C:\Projects\GuessQuest
```

### Step 2: Build the Application
Run the build script:
```cmd
build.bat
```
*What happens:*
1. The script verifies that Java 21 is installed.
2. It compiles `tools/IconGenerator.java` and executes it to create all icons in `resources/icons/`.
3. It compiles all application classes under `src/` to `out/classes/`.
4. It copies `resources/` into `out/classes/resources/` so the application can load them from the classpath.

### Step 3: Run the Application
Launch the GUI:
```cmd
run.bat
```
*What happens:*
* A window titled `GuessQuest — Multiplayer Number & Word Game (Roll 294)` appears.
* The custom neon lime compass icon appears in the window title bar and Windows taskbar.
* You can navigate between **Host Game**, **Join Game**, and **About Quest**.

### Step 4: Clean Build Artifacts (Optional)
To delete all compiled classes and start fresh:
```cmd
clean.bat
```

---

## 4. Input Validation Rules

* **Player Handle / Username:**
  * Must be **3 to 16 characters**.
  * Only alphanumeric characters (`a-z`, `A-Z`, `0-9`) and underscores (`_`) allowed. Spaces or punctuation are rejected.
* **Server Port:**
  * Must be an integer between **1024 and 65535**.
  * Default is **`5294`** (incorporates Roll No **294**).
  * System-reserved ports (`0 - 1023`) are rejected.
* **Server Address / Host:**
  * Accepts `localhost` or valid IPv4 format (e.g. `127.0.0.1` or `192.168.1.15`).

---

## 5. Architectural Deep-Dive for Viva

### Q1: What is the Event Dispatch Thread (EDT) and why does `Main.java` use `SwingUtilities.invokeLater`?
* **Answer (English):** Swing is a single-threaded GUI toolkit. If user interface components are created or updated from multiple background threads, race conditions or UI corruption will occur. `SwingUtilities.invokeLater` places the GUI initialization task onto the Event Dispatch Thread (EDT), guaranteeing thread-safety.
* **Hinglish:** Swing single-threaded architecture pe kaam karta hai. Agar hum main thread ya background thread se window draw karenge toh screen freeze ya flicker ho sakti hai. `invokeLater` code ko EDT queue me daalta hai taaki GUI smoothly aur safely render ho sake.

### Q2: Why did you use `CardLayout` instead of opening multiple `JFrame` windows?
* **Answer (English):** `CardLayout` treats each screen as a "card" inside a single top-level `JFrame`. Switching screens simply reveals a different card in the same window container. This avoids the visual flash of windows opening and closing, preserves window state, and prevents memory leaks from un-disposed frames.
* **Hinglish:** Bar-bar naye `JFrame` open aur close karne se screen flicker hoti hai aur memory leak ka khatra hota hai. `CardLayout` me ek hi window rehti hai aur uske andar panels taash ke patton (cards) ki tarah switch hote hain.

### Q3: Why does `MainFrame` use `frame.setIconImages(...)` with multiple image resolutions instead of a single image?
* **Answer (English):** Different components of Windows require icons at different pixel sizes: the title bar uses 16x16, the system menu and taskbar use 32x32 or 48x48, and High-DPI screens or Alt+Tab use 64x64, 128x128, or 256x256. Passing an image ladder allows the Windows OS to select the mathematically sharpest resolution without blurry scaling artifacts.
* **Hinglish:** Windows me title bar ko chhota (16px) icon chahiye, taskbar ko medium (32px ya 48px), aur Alt+Tab ya high-resolution display pe bada (128px/256px) icon chahiye. Agar hum ek hi icon denge toh woh stretch hoke dhundhla (blurry) ho jaayega. List dene se Windows apne aap sabse sharp icon pick karta hai.

### Q4: How is `guessquest.ico` created without external software or 3rd-party libraries?
* **Answer (English):** `IconGenerator.java` uses the native Java 2D drawing pipeline (`Graphics2D`) with bicubic interpolation and antialiasing to draw the logo and icon. It then implements the binary Microsoft Windows `.ico` specification directly using `FileOutputStream`: writing the 6-byte `ICONDIR` header, 16-byte `ICONDIRENTRY` records in Little-Endian byte order, and embedding standard PNG data streams.
* **Hinglish:** Humne Java2D ke `Graphics2D` se pehle icons draw kiye. Fir Windows `.ico` file format ke binary specification ke hisab se `ICONDIR` aur `ICONDIRENTRY` byte-by-byte Little-Endian format me write karke valid `.ico` file generate ki, bina kisi external tool ya library ke.

### Q5: Why is the server architecture called "Server-Authoritative"?
* **Answer (English):** In a server-authoritative model, the server is the single source of truth. The server generates secret numbers and words, runs the round timer, calculates scores, and decides whether a player's guess is correct. The client is purely an input/rendering terminal. This prevents client-side cheating or state desynchronization.
* **Hinglish:** Game ka pura control aur decision server ke paas hota hai — secret word/number kya hai, kiska score kitna hai, timer kitna bacha hai. Client sirf player ka guess server ko bhejta hai. Isse koi bhi player apne client code me cheating nahi kar sakta.
