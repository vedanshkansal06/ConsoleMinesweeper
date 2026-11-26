@echo off
rem Runs the game (build first with build.bat).
cd /d "%~dp0"
if not exist out\minesweeper\app\Main.class (
    echo The game is not built yet. Run build.bat first.
    pause
    exit /b 1
)
java -cp out minesweeper.app.Main
pause
