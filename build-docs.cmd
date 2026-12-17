@echo off
setlocal
cd /d "%~dp0"
if not exist build\tools mkdir build\tools
javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options -d build\tools tools\BuildDocs.java
if errorlevel 1 goto fail
java -cp build\tools BuildDocs
if errorlevel 1 goto fail
exit /b 0
:fail
pause
exit /b 1
