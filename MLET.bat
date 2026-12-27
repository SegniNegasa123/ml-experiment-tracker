@echo off
rem Builds MLET and opens the window. Double-click this file to start.
cd /d "%~dp0"
javac -encoding UTF-8 -d out -sourcepath src src\mlet\gui\App.java src\mlet\Main.java
if errorlevel 1 (
    echo Could not build MLET. Install JDK 17 or newer, then try again.
    pause
    exit /b 1
)
start "" javaw -cp out mlet.gui.App
