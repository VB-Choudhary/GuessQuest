@echo off
setlocal EnableExtensions EnableDelayedExpansion

title GuessQuest - Test Verification

echo ============================================================
echo          GuessQuest Automated Test Suite (Java 21)
echo          Project 9: Multiplayer Number/Word Game
echo                     Roll No: 294
echo ============================================================
echo.

REM --- 1. Locate Java 21 JDK ---
set "JAVA_CMD="

where java >nul 2>&1
if %ERRORLEVEL% equ 0 (
    set "JAVA_CMD=java"
) else (
    if defined JAVA_HOME (
        if exist "%JAVA_HOME%\bin\java.exe" (
            set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
        )
    )
)

if not defined JAVA_CMD (
    for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-21*" "C:\Program Files\Java\jdk-21*" "C:\Program Files\Microsoft\jdk-21*" "C:\Program Files\Amazon Corretto\jdk21*") do (
        if exist "%%~D\bin\java.exe" (
            set "JAVA_CMD=%%~D\bin\java.exe"
        )
    )
)

if not defined JAVA_CMD (
    echo [ERROR] Java 21 was not found!
    exit /b 1
)

REM --- 2. Ensure Code is Built ---
if not exist "out\classes\com\guessquest\app\Main.class" (
    echo Building project first...
    call build.bat
    if %ERRORLEVEL% neq 0 (
        echo [ERROR] Build failed. Cannot run tests.
        exit /b 1
    )
)

REM --- 3. Execute Plain-Java TestRunner ---
echo Running test suites...
echo.
"%JAVA_CMD%" -cp "out\classes" test.TestRunner
set TEST_EXIT=%ERRORLEVEL%

if %TEST_EXIT% neq 0 (
    echo [TEST FAILURE] Verification failed with exit code %TEST_EXIT%.
    exit /b %TEST_EXIT%
)

echo [TEST SUCCESS] All GuessQuest test suites passed!
exit /b 0
