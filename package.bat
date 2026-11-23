@echo off
setlocal EnableExtensions EnableDelayedExpansion

title GuessQuest - Packaging and Windows Installer Engine

echo ============================================================
echo          GuessQuest Packaging and Installer (Java 21)
echo          Project 9: Multiplayer Number/Word Game
echo                     Roll No: 294
echo ============================================================
echo.

REM --- 1. Locate Java 21 Tools (javac, jar, jpackage) ---
set "JAVA_CMD="
set "JAVAC_CMD="
set "JAR_CMD="
set "JPACKAGE_CMD="

where javac >nul 2>&1
if %ERRORLEVEL% equ 0 (
    set "JAVAC_CMD=javac"
    set "JAVA_CMD=java"
    set "JAR_CMD=jar"
    set "JPACKAGE_CMD=jpackage"
) else (
    if defined JAVA_HOME (
        if exist "%JAVA_HOME%\bin\javac.exe" (
            set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
            set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
            set "JAR_CMD=%JAVA_HOME%\bin\jar.exe"
            set "JPACKAGE_CMD=%JAVA_HOME%\bin\jpackage.exe"
        )
    )
)

if not defined JAVAC_CMD (
    for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-21*" "C:\Program Files\Java\jdk-21*" "C:\Program Files\Microsoft\jdk-21*" "C:\Program Files\Amazon Corretto\jdk21*") do (
        if exist "%%~D\bin\javac.exe" (
            set "JAVAC_CMD=%%~D\bin\javac.exe"
            set "JAVA_CMD=%%~D\bin\java.exe"
            set "JAR_CMD=%%~D\bin\jar.exe"
            set "JPACKAGE_CMD=%%~D\bin\jpackage.exe"
        )
    )
)

if not defined JAVAC_CMD (
    echo [ERROR] JDK 21 tools could not be located!
    exit /b 1
)

echo [OK] JDK 21 tools verified:
"%JAVA_CMD%" -version
echo.

REM --- 2. Clean & Build Workspace ---
echo [1/4] Running fresh project build...
call build.bat
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Build failed. Halting packaging.
    exit /b 1
)
echo.

REM --- 3. Package Executable JAR (out\GuessQuest.jar) ---
echo [2/4] Assembling standalone executable JAR...
if not exist "out" mkdir "out"
if exist "out\GuessQuest.jar" del /F /Q "out\GuessQuest.jar"

"%JAR_CMD%" --create --file "out\GuessQuest.jar" --main-class com.guessquest.app.Main -C "out\classes" .
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Failed to create out\GuessQuest.jar
    exit /b 1
)

echo [OK] Successfully generated: out\GuessQuest.jar
echo.

REM --- 4. Locate WiX Toolset for Windows Installer ---
echo [3/4] Checking WiX Toolset for Windows installer generation...
set "WIX_FOUND=0"
where candle >nul 2>&1
if %ERRORLEVEL% equ 0 (
    set "WIX_FOUND=1"
) else (
    for %%W in (
        "C:\Program Files (x86)\WiX Toolset v3.14\bin"
        "C:\Program Files (x86)\WiX Toolset v3.11\bin"
        "C:\Program Files\WiX Toolset v3.14\bin"
        "C:\Program Files\WiX Toolset v3.11\bin"
        "%LOCALAPPDATA%\Programs\WiX Toolset v3.11\bin"
    ) do (
        if exist "%%~W\candle.exe" (
            set "PATH=%%~W;!PATH!"
            set "WIX_FOUND=1"
        )
    )
)

if not exist "installer" mkdir "installer"

REM --- 5. Generate Standalone Application Image (jlink embedded JRE) ---
echo Generating standalone application image (embedded minimal JRE)...
if exist "installer\app-image" rmdir /S /Q "installer\app-image"

"%JPACKAGE_CMD%" --type app-image ^
    --input "out" ^
    --name "GuessQuest" ^
    --main-jar "GuessQuest.jar" ^
    --main-class com.guessquest.app.Main ^
    --dest "installer\app-image" ^
    --icon "resources\branding\guessquest.ico" ^
    --add-modules java.base,java.desktop,java.logging

if %ERRORLEVEL% equ 0 (
    echo [OK] Standalone portable app generated at: installer\app-image\GuessQuest\GuessQuest.exe
) else (
    echo [WARNING] Failed to generate app-image.
)
echo.

REM --- 6. Build Windows .exe Installer ---
echo [4/4] Building Windows executable installer...
if "%WIX_FOUND%"=="1" (
    echo WiX Toolset detected. Generating single-file installer: GuessQuest-1.0.0.exe...
    "%JPACKAGE_CMD%" --type exe ^
        --input "out" ^
        --name "GuessQuest" ^
        --app-version 1.0.0 ^
        --vendor "Student Roll 294" ^
        --description "GuessQuest Multiplayer LAN Number and Word Game" ^
        --main-jar "GuessQuest.jar" ^
        --main-class com.guessquest.app.Main ^
        --dest "installer" ^
        --icon "resources\branding\guessquest.ico" ^
        --win-shortcut ^
        --win-menu ^
        --win-dir-chooser ^
        --win-menu-group "GuessQuest" ^
        --add-modules java.base,java.desktop,java.logging

    if %ERRORLEVEL% equ 0 (
        echo [OK] Windows Installer successfully created: installer\GuessQuest-1.0.0.exe
    ) else (
        echo [ERROR] jpackage failed to generate .exe installer.
    )
) else (
    echo [NOTE] WiX Toolset 3.11 or 3.14 is not installed on this machine yet.
    echo.
    echo To generate the single-file installer GuessQuest-1.0.0.exe:
    echo   Run this command in an Administrator Command Prompt:
    echo     winget install WiXToolset.WiXToolset
    echo   Then re-run package.bat!
    echo.
    echo The standalone portable app with embedded Java runtime is ready to run at:
    echo   installer\app-image\GuessQuest\GuessQuest.exe
)

echo.
echo ============================================================
echo              PACKAGING COMPLETED!
echo ============================================================
echo 1. Standalone JAR:  out\GuessQuest.jar
echo 2. Portable App:    installer\app-image\GuessQuest\GuessQuest.exe
if "%WIX_FOUND%"=="1" (
    echo 3. Installer EXE:   installer\GuessQuest-1.0.0.exe
)
echo ============================================================
echo.
exit /b 0
