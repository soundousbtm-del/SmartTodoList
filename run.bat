@echo off
setlocal
cd /d "%~dp0"
if not exist "out" mkdir "out"
echo Compiling Java backend...
javac -d out backend\src\smarttask\*.java
if errorlevel 1 (
  echo Compilation failed. Check that JDK 17+ is installed and on PATH.
  pause
  exit /b 1
)
echo Starting Daylight at http://localhost:8081
java -cp out smarttask.Main 8081
