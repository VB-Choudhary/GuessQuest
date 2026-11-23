# GuessQuest — Comprehensive Testing Manual & Verification Guide
**Project:** College Java Project (Section C) | Individual | Roll No: **294** | Project 9: Multiplayer Number/Word Game  
**Target Environment:** Pure Java 21 LTS | Windows Command Prompt (`cmd.exe`)

---

## 1. Automated Test Suite Execution

GuessQuest includes a built-in plain-Java automated test runner requiring **zero external testing libraries (no JUnit required)**.

To compile the project and run all automated test suites:
```cmd
cd C:\Projects\GuessQuest
test.bat
```

### Automated Suites Executed:
1. **`ScoreCalculatorTest`:** Verifies 1st/2nd/3rd/4th/5th+ solve order base points, proportional time bonuses (up to 50 pts), unsolved zeros, and speed boundary conditions.
2. **`LeaderboardTest`:** Verifies cumulative points sorting, Tie-Break 1 (rounds won), Tie-Break 2 (total solve time), and strict Co-Winner declaration.
3. **`NumberModeTest`:** Verifies random target generation within `[min, max]`, public clue concealment, higher/lower directional hints, out-of-range rejection, and parity hints at 50% elapsed time.
4. **`WordModeTest`:** Verifies word repository fetching, anagram scrambling, length validation, case-insensitive correctness, and progressive letter reveals at 40% and 70% elapsed time.
5. **`ValidatorTest`:** Verifies player handles (3–16 alphanumeric), network host formats (IPv4 & hostnames), and port ranges (1024–65535).
6. **`WordRepositoryTest`:** Verifies loading 75+ words across 5 categories from `data/words.txt` and embedded in-memory fallback resilience.
7. **`NetworkLobbyIntegrationTest`:** Multi-client socket test verifying 3 simultaneous connections, case-insensitive duplicate name rejection, abrupt client termination detection, and full-round completion in both Number and Word modes.

---

## 2. Manual Verification Test Matrix

| ID | Feature Under Test | Test Steps | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **TC-01** | **Input Validation** | On `JoinPanel`, enter username `a` (less than 3 chars) or `user name` (with spaces). Click *Connect*. | Red inline error displayed: *"Username must be at least 3 characters."* No socket connection attempted. | **PASS** |
| **TC-02** | **Port Boundary** | On `HostSetupPanel`, enter port `80` (reserved) or `70000` (out of range). Click *Launch Server*. | Red inline error: *"Port must be >= 1024"* or *"Port cannot exceed 65535"*. Server does not bind. | **PASS** |
| **TC-03** | **Duplicate Username** | Start Server. Connect Client 1 with handle `Player_Bob`. Open Client 2 and enter `player_bob` (lowercase). Click *Connect*. | Client 2 receives rejection dialog: *"Username 'player_bob' is already taken in this lobby."* Connection closed. | **PASS** |
| **TC-04** | **Host Permissions** | Connect Client 1 (Host) and Client 2. On Client 2's screen, check for the *Start Match* button. | *Start Match* button is visible only to the Host. Regular players only see *Toggle Ready*. | **PASS** |
| **TC-05** | **Readiness Prerequisite**| With 2 players in lobby, Host attempts to click *Start Match* while Player 2 has status `WAITING`. | *Start Match* button is disabled with tooltip *"Requires at least 2 players and all players READY"*. | **PASS** |
| **TC-06** | **Number Mode Guessing**| Start Guess the Number round (1..100). Guess `25` when secret is `50`. Guess `75`. | First guess feedback displays: `Too LOW! (25 < Secret)`. Second displays: `Too HIGH! (75 > Secret)`. | **PASS** |
| **TC-07** | **Word Mode Anagram** | Start Guess the Word round. Inspect clue banner. Enter incorrect word length. Enter correct word in lowercase. | Scrambled letters displayed. Length mismatch warning shown on bad length. Lowercase input accepted as correct. | **PASS** |
| **TC-08** | **Solve Tracking** | Player 1 solves word in 12.0s. Check Player 2's screen. | Player 2's Opponents list immediately updates: `• Player 1 solved! (#1 in 12.0s)`. Player 1's input disabled. | **PASS** |
| **TC-09** | **Round Conclusion** | All players submit correct guess before timer expires. | Round ends immediately without waiting for remaining timer. Summary popup displays revealed answer & leaderboard. | **PASS** |
| **TC-10** | **Tie-Break Ceremony** | Players finish tournament with equal scores and solve times. | `WinnerPanel` formally announces `Co-Winners: Player A & Player B`. Final podium lists full standings. | **PASS** |
| **TC-11** | **Play Again Flow** | On `WinnerPanel`, Host clicks *Play Again*. | Scores reset to 0 for all players, same players remain gathered in lobby, tournament restarts cleanly. | **PASS** |
| **TC-12** | **Settings Persistence** | Close GuessQuest. Reopen `run.bat` and click *Join Game*. | Previous handle, host IP, and port are automatically pre-populated from `%APPDATA%\GuessQuest\settings.properties`. | **PASS** |
| **TC-13** | **CSV & Serialization**| Finish a tournament match. Open *Match Records & Scores*. | Finished match appears in CSV Match History tab; high scores appear in Serialized Top Scores tab. | **PASS** |
| **TC-14** | **Abrupt Disconnect** | 3 players in lobby. Kill client 3's terminal window (`Ctrl+C` or Close). | Server detects socket EOF; client 3 is removed from table on other screens; player count drops to 2 without crash. | **PASS** |
| **TC-15** | **Host Termination** | Host closes window during gameplay. | All connected clients receive `SERVER_SHUTDOWN` notice dialog and return to Start screen safely. | **PASS** |

---

## 3. Guide: Testing 3 Instances on One PC

1. **Terminal 1 (Host Server & Host Player):**
   ```cmd
   cd C:\Projects\GuessQuest
   run.bat
   ```
   * Click **Host Game** -> Click **Launch Server** (port `5294`).
   * On Host Dashboard, click **Join Lobby as Player** (joins as `Host_294`).

2. **Terminal 2 (Player 2):**
   ```cmd
   cd C:\Projects\GuessQuest
   run.bat
   ```
   * Click **Join Game** -> Handle: `Alice` -> Host: `127.0.0.1` -> Port: `5294`.
   * Click **Connect** -> Click **Set Ready**.

3. **Terminal 3 (Player 3):**
   ```cmd
   cd C:\Projects\GuessQuest
   run.bat
   ```
   * Click **Join Game** -> Handle: `Bob` -> Host: `127.0.0.1` -> Port: `5294`.
   * Click **Connect** -> Click **Set Ready**.

4. **Start Match:**
   * On Terminal 1, click **Start Match**.
   * All 3 windows seamlessly navigate to the synchronized gameplay screen.

---

## 4. Guide: Testing Across 2 Physical Computers (LAN / Wi-Fi)

### Step 1: Discover Host PC IP
On Computer 1 (Host):
1. Open Command Prompt:
   ```cmd
   ipconfig
   ```
2. Locate your active adapter (e.g. `Wireless LAN adapter Wi-Fi`) and find the **IPv4 Address** (e.g. `192.168.1.25`).
*(Alternatively, look at the top bar of the GuessQuest Host Dashboard, which detects this automatically).*

### Step 2: Open Inbound Port on Windows Defender Firewall (Host PC Only)
On Computer 1, open Command Prompt **as Administrator**:
```cmd
netsh advfirewall firewall add rule name="GuessQuest Game Port" dir=in action=allow protocol=TCP localport=5294
```

### Step 3: Verify Network Connectivity (Ping Check)
On Computer 2 (Client), verify that Computer 1 can be reached over Wi-Fi:
```cmd
ping 192.168.1.25
```
*(You should see 4 successful replies. If it times out, verify both laptops are on the same Wi-Fi network and not on a "Guest" network with client isolation).*

### Step 4: Connect Client PC
On Computer 2:
1. Run `run.bat`.
2. Click **Join Game**.
3. Handle: `Laptop2_Player`.
4. Server IP: `192.168.1.25` (Host's IP from Step 1).
5. Port: `5294`.
6. Click **Connect**.
