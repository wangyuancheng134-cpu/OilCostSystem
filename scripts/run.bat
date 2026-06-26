@echo off
setlocal
cd /d "%~dp0.."

if not exist target\classes mkdir target\classes

javac -encoding UTF-8 -cp "lib/*" -d target\classes src\*.java
if errorlevel 1 (
    echo Build failed.
    exit /b 1
)

java -Dfile.encoding=UTF-8 -cp "target\classes;lib/*" MainFrame
