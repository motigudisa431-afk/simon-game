@echo off
echo Compiling all files in the current folder...
javac *.java
if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b
)
echo Starting Program...
java Main
pause
