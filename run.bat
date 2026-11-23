@echo off
setlocal EnableExtensions EnableDelayedExpansion

title GuessQuest - Launcher

REM --- 1. Locate Java 21 JRE / JDK ---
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
    echo [ERROR] Java Runtime was not found!
    echo Please make sure Java 21 is installed and available in PATH or JAVA_HOME.
    exit /b 1
)

REM --- 2. Verify Output Classes Exist ---
if not exist "out\classes\com\guessquest\app\Main.class" (
    echo [WARNING] GuessQuest has not been built yet or compiled classes are missing.
    echo Running build.bat first...
    call build.bat
    if %ERRORLEVEL% neq 0 (
        echo [ERROR] Build failed. Cannot launch application.
        exit /b 1
    )
)

REM --- 3. Launch GuessQuest Application ---
echo Starting GuessQuest...
"%JAVA_CMD%" -cp "out\classes" com.guessquest.app.Main
set EXIT_CODE=%ERRORLEVEL%

if %EXIT_CODE% neq 0 (
    echo.
    echo [NOTE] GuessQuest closed with exit code %EXIT_CODE%.
)
exit /b %EXIT_CODE%
