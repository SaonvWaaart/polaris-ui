@echo off
setlocal
cd /d "%~dp0"
set "JAVA=java"
set "JAVAC=javac"
if defined JAVA_HOME (
 set "JAVA=%JAVA_HOME%\bin\java.exe"
 set "JAVAC=%JAVA_HOME%\bin\javac.exe"
)
if not exist build\tools mkdir build\tools
"%JAVAC%" -encoding UTF-8 -source 8 -target 8 -Xlint:-options -d build\tools tools\Build.java
if errorlevel 1 goto fail
"%JAVA%" -cp build\tools Build %*
if errorlevel 1 goto fail
exit /b 0
:fail
echo Build failed. Read the compiler message above.
pause
exit /b 1
