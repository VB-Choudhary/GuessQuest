# GuessQuest - Installation and Packaging Guide

**Project:** LAN Multiplayer Number and Word Game (Project 9)  
**Author:** Roll No: 294, Section C  
**Target Environment:** Windows 10 / Windows 11 (64-bit)  
**Java Version:** Eclipse Adoptium Temurin OpenJDK 21 LTS  

---

## 1. Overview of Distribution Formats

GuessQuest provides three distinct ways to package and execute on Windows:

| Format | Output Location | Requires Installed JRE? | Description |
| :--- | :--- | :--- | :--- |
| **1. Windows Single-File Installer (`.exe`)** | `installer\GuessQuest-1.0.0.exe` | **No** (Bundled minimal JRE) | Standard Windows setup wizard with Start Menu shortcuts, Desktop icon, directory chooser, and Control Panel Uninstaller. Requires WiX Toolset v3.11/v3.14 to build. |
| **2. Standalone Portable App (`.exe`)** | `installer\app-image\GuessQuest\GuessQuest.exe` | **No** (Bundled minimal JRE) | Zero-dependency portable application. Double-click to run immediately on any Windows PC without installing Java or WiX. Built natively using `jpackage --type app-image`. |
| **3. Executable JAR** | `out\GuessQuest.jar` | **Yes** (Java 21+) | Standalone cross-platform JAR file. Launched with `java -jar out\GuessQuest.jar`. |

---

## 2. Prerequisites for Building the Installer

1. **Java Development Kit 21 (Temurin JDK 21 LTS)**
   - Verify by opening Command Prompt (`cmd.exe`) and running:
     ```cmd
     javac -version
     ```
     *Expected output:* `javac 21.0.13.1` (or any 21.x version).
   - If not found in `PATH`, set `JAVA_HOME`:
     ```cmd
     setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
     ```

2. **WiX Toolset (Required only for generating `GuessQuest-1.0.0.exe` installer)**
   - `jpackage.exe` in JDK 21 on Windows invokes `candle.exe` and `light.exe` to package `.msi` and `.exe` installers.
   - **Important Note:** WiX v4/v5 do **not** support `jpackage` legacy tooling; JDK 21 specifically requires **WiX Toolset v3.11.2** or **v3.14.1**.
   - **How to Install WiX Toolset v3:**
     - **Option A (Recommended via winget):**
       Open **Command Prompt as Administrator** (Right-click Start > Terminal/Command Prompt (Admin)) and run:
       ```cmd
       winget install WiXToolset.WiXToolset
       ```
     - **Option B (Official Direct MSI Download):**
       Download `wix314.exe` or `wix311.exe` from GitHub Releases (`github.com/wixtoolset/wix3/releases`), install it, and ensure `candle.exe` is added to your system `PATH` (typically installed to `C:\Program Files (x86)\WiX Toolset v3.14\bin`).

---

## 3. How to Package GuessQuest

Run the automated one-click packaging batch script from the project root:

```cmd
package.bat
```

### What `package.bat` Does Automatically:
1. **Verification**: Checks JDK 21 tools (`javac`, `jar`, `jpackage`).
2. **Clean & Build**: Generates brand icons (`IconGenerator`), compiles all Java classes, and syncs runtime assets (including `words.txt`).
3. **Executable JAR**: Packs `out\GuessQuest.jar` with `Main-Class: com.guessquest.app.Main`.
4. **App Image (jlink modular JRE)**: Uses `jpackage` to bundle a lightweight custom runtime with only the necessary JDK modules (`java.base`, `java.desktop`, `java.logging`), cutting disk footprint significantly.
5. **Windows Installer**: If WiX Toolset is detected, creates `installer\GuessQuest-1.0.0.exe`. If WiX is not yet installed, it creates the portable app-image and displays clear instructions on how to install WiX.

---

## 4. How to Test the Installed Application

### Step 1: Run the Executable Installer
1. Navigate to the `installer\` directory.
2. Double-click `GuessQuest-1.0.0.exe`.
3. The Setup Wizard will open:
   - Accept the license / default options.
   - Choose the install folder (defaults to `C:\Program Files\GuessQuest` or `%LOCALAPPDATA%\Programs\GuessQuest`).
   - Leave "Create desktop shortcut" and "Add to Start Menu" checked.
   - Click **Install** and then **Finish**.

*(If running the portable version instead, navigate to `installer\app-image\GuessQuest\` and double-click `GuessQuest.exe`.)*

### Step 2: Post-Install Verification Checklist

- [ ] **Desktop & Start Menu:** Verify that the "GuessQuest" shortcut appears on your Desktop and in the Start Menu under the "GuessQuest" folder.
- [ ] **Custom Icon Display:** Confirm that the custom Glowing Compass Question-Mark icon is displayed in:
  - The Desktop shortcut
  - The Windows Taskbar when launched
  - The top-left corner of the GuessQuest window
- [ ] **First-Run File Initialization:**
  - Open Windows Run (`Win + R`), type `%APPDATA%\GuessQuest`, and press Enter.
  - Verify that the following files are automatically created:
    - `settings.properties` (stores host/player preferences)
    - `words.txt` (extracted from the internal JAR database for offline gameplay)
    - `guessquest.log.0` (rolling system diagnostic logs)
- [ ] **Local Multiplayer Simulation:**
  - Launch Instance 1 from Start Menu: Click **Host Game** -> Port `5294` -> Start Server.
  - Launch Instance 2 (either from Start Menu or via `run.bat`): Enter username, Server IP `127.0.0.1`, Port `5294` -> Join Game.
  - Verify that both players appear in the Lobby and can Ready up and play through Number and Word modes.
- [ ] **History & Serialization Verification:**
  - Complete a 2-round game.
  - Check `%APPDATA%\GuessQuest` for:
    - `match_history.csv` (human-readable CSV log)
    - `all_time_top_scores.dat` (binary serialized leaderboard cache)
  - Click **All-Time Scores** on the main menu to confirm scores render correctly.
- [ ] **Clean Uninstallation:**
  - Open **Windows Settings > Apps > Installed apps** (or `appwiz.cpl` in Control Panel).
  - Find **GuessQuest**, click the three dots, and select **Uninstall**.
  - Verify that the app files in `Program Files` are cleanly removed.

---

## 5. Troubleshooting & Common Packaging Errors

### 1. `WiX Toolset is not installed on this machine yet`
- **Cause:** `jpackage` looks for `candle.exe` and `light.exe` in the system `PATH`.
- **Fix:** Install WiX Toolset v3 via:
  ```cmd
  winget install WiXToolset.WiXToolset
  ```
  Close and reopen Command Prompt so the updated `PATH` takes effect, then re-run `package.bat`.

### 2. `'javac' is not recognized as an internal or external command`
- **Cause:** JDK 21 `bin` directory is missing from Windows `PATH`.
- **Fix:** Set `JAVA_HOME` in your current terminal:
  ```cmd
  set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot
  set PATH=%JAVA_HOME%\bin;%PATH%
  ```

### 3. `Error: Invalid or corrupt icon file`
- **Cause:** `jpackage` on Windows requires a true binary multi-resolution `.ico` file containing proper standard ICO headers (`0x0000`, `0x0001`), NOT a renamed PNG file.
- **Fix:** Run `build.bat`. GuessQuest includes `tools/IconGenerator.java` which programmatically writes an authentic multi-frame binary ICO file (`resources\branding\guessquest.ico`) containing 16x16, 32x32, 48x48, 64x64, 128x128, and 256x256 dimensions.

### 4. `Error: jlink missing module` or `ClassNotFoundException` in packaged app
- **Cause:** If additional Java desktop or logging classes are referenced without specifying their module, the stripped runtime will omit them.
- **Fix:** `package.bat` specifies `--add-modules java.base,java.desktop,java.logging`. This provides the complete Swing/AWT GUI stack and `java.util.logging` without bundling unnecessary enterprise modules.

### 5. `Windows Defender SmartScreen prevented an unrecognized app from starting`
- **Cause:** The installer is self-signed/unsigned (standard for academic university projects).
- **Fix:** Click **More info** -> **Run anyway**. Explain at the viva that commercial software uses a paid Authenticode code-signing certificate (such as DigiCert or Sectigo), which is not required for college project evaluations.
