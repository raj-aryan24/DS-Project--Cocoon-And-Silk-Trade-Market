@echo off
REM ===== Cocoon and Silk Marketplace - Windows run script =====
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
set P=src\com\cocoonsilk
javac -d out %P%\*.java %P%\model\*.java %P%\phase1\*.java %P%\phase2\*.java %P%\phase3\*.java %P%\phase4\*.java %P%\service\*.java %P%\server\*.java
if errorlevel 1 (
  echo Compilation failed. Make sure JDK 11 or newer is installed and javac is on PATH.
  pause
  exit /b 1
)

if /I "%1"=="test" (
  java -cp out com.cocoonsilk.TestRunner
  pause
  exit /b
)

start "" http://localhost:8080
java -cp out com.cocoonsilk.Main 8080
pause
