@echo off
setlocal
cd /d "%~dp0"
set "JAVA=java"
if defined JAVA_HOME set "JAVA=%JAVA_HOME%\bin\java.exe"
"%JAVA%" -jar "%~dp0demo\liquidglass-ui-demo-jdk21.jar" %*
if errorlevel 1 pause
