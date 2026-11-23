if not defined JAVAC_CMD (for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-21*") do (if exist "%%~D\bin\javac.exe" (set "JAVAC_CMD=%%~D\bin\javac.exe")))  
