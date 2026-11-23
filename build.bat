@echo off
setlocal EnableExtensions EnableDelayedExpansion

title GuessQuest - Build System

echo ============================================================
echo           GuessQuest Project Build - Java 21 LTS
echo          Project 9: Multiplayer Number/Word Game
echo                     Roll No: 294
echo ============================================================
echo.

REM --- 1. Locate Java 21 JDK ---
set "JAVA_CMD="
set "JAVAC_CMD="

where javac >nul 2>&1
if %ERRORLEVEL% equ 0 (
    set "JAVAC_CMD=javac"
    set "JAVA_CMD=java"
) else (
    if defined JAVA_HOME (
        if exist "%JAVA_HOME%\bin\javac.exe" (
            set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
            set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
        )
    )
)

if not defined JAVAC_CMD (
    for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-21*" "C:\Program Files\Java\jdk-21*" "C:\Program Files\Microsoft\jdk-21*" "C:\Program Files\Amazon Corretto\jdk21*") do (
        if exist "%%~D\bin\javac.exe" (
            set "JAVAC_CMD=%%~D\bin\javac.exe"
            set "JAVA_CMD=%%~D\bin\java.exe"
        )
    )
)

if not defined JAVAC_CMD (
    echo [ERROR] Java Development Kit 21 was not found!
    echo.
    echo Please make sure Java 21 JDK is installed.
    echo If it is already installed, either:
    echo   1. Add its bin folder to your Windows PATH environment variable, OR
    echo   2. Set the JAVA_HOME environment variable to your JDK 21 root folder.
    echo.
    echo Build aborted.
    exit /b 1
)

REM --- 2. Verify Java Version is 21 ---
"%JAVAC_CMD%" -version 2>&1 | findstr "21." >nul
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Incorrect Java version detected!
    echo GuessQuest requires Java 21 LTS.
    echo Detected compiler version:
    "%JAVAC_CMD%" -version
    echo.
    echo Please configure JDK 21 in your PATH or JAVA_HOME.
    exit /b 1
)

echo [OK] JDK 21 verified:
"%JAVAC_CMD%" -version
echo.

REM --- 3. Prepare Directory Structure ---
if not exist "out\classes" mkdir "out\classes"
if not exist "resources\icons" mkdir "resources\icons"
if not exist "data" mkdir "data"
if not exist "docs" mkdir "docs"

REM --- 4. Build and Run IconGenerator ---
echo [1/3] Generating custom branding assets and guessquest.ico...
"%JAVAC_CMD%" -d "out\classes" "tools\IconGenerator.java"
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Failed to compile tools\IconGenerator.java
    exit /b 1
)

"%JAVA_CMD%" -cp "out\classes" tools.IconGenerator
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Failed to generate visual assets!
    exit /b 1
)
echo [OK] Branding assets generated in resources\icons\
echo.

REM --- 5. Compile Application Source Code ---
echo [2/3] Compiling GuessQuest source code and test harnesses...
dir /s /b "src\*.java" "test\*.java" > "out\sources.txt"
if %ERRORLEVEL% neq 0 (
    echo [ERROR] No Java source files found in src\
    exit /b 1
)

"%JAVAC_CMD%" -d "out\classes" -cp "out\classes" @"out\sources.txt"
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Compilation failed! Review the errors above.
    exit /b 1
)
del "out\sources.txt"
echo [OK] All Java classes compiled successfully to out\classes\
echo.

REM --- 6. Copy Resources to Output Classes ---
echo [3/3] Syncing runtime resources...
xcopy /E /I /Y "resources" "out\classes\resources" >nul
if not exist "out\classes\data" mkdir "out\classes\data"
copy /Y "data\words.txt" "out\classes\data\words.txt" >nul
if %ERRORLEVEL% neq 0 (
    echo [WARNING] Failed to copy resources directory.
) else (
    echo [OK] Resources and words database copied to out\classes\
)

echo.
echo ============================================================
echo              BUILD FINISHED SUCCESSFULLY!
echo  Run "run.bat" to start GuessQuest.
echo ============================================================
echo.
exit /b 0
