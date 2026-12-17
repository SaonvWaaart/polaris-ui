@echo off
setlocal
cd /d "%~dp0"
set "T=8"
set "MAIN=Main"
if not "%~1"=="" set "T=%~1"
if not "%~2"=="" set "MAIN=%~2"
call compile-examples.cmd %T%
if errorlevel 1 goto fail
java -cp "build\examples-jdk%T%;jdk%T%\lib\liquidglass-ui-jdk%T%.jar" %MAIN%
if errorlevel 1 goto fail
exit /b 0
:fail
pause
exit /b 1
