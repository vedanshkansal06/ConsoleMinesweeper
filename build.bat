@echo off
rem Compiles the game into the "out" folder. Works from any location, even paths with spaces.
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo ERROR: javac was not found. Install a JDK ^(not just a JRE^) and add its bin folder to PATH.
    echo Check with:  javac -version
    pause
    exit /b 1
)

if not exist out mkdir out

rem Main.java pulls in every other class through -sourcepath, so no file list is needed.
javac -d out -sourcepath src src\minesweeper\app\Main.java
if errorlevel 1 (
    echo.
    echo BUILD FAILED - see the messages above.
    pause
    exit /b 1
)

echo Build finished. Class files are in the "out" folder. Now run run.bat
pause
