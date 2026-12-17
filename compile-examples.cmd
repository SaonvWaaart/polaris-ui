@echo off
setlocal
cd /d "%~dp0"
set "T=8"
if not "%~1"=="" set "T=%~1"
if not exist build\tools mkdir build\tools
javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options -d build\tools tools\BuildExamples.java
if errorlevel 1 exit /b 1
java -cp build\tools BuildExamples %T%
