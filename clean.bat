@echo off
title GuessQuest - Clean

echo ============================================================
echo               Cleaning GuessQuest Workspace
echo ============================================================

if exist "out" (
    echo Removing output directory: out\
    rmdir /S /Q "out"
)

if exist "*.log" (
    echo Cleaning log files...
    del /Q "*.log"
)

echo [OK] Workspace cleaned successfully.
echo.
exit /b 0
