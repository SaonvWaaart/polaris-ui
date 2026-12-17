@echo off
setlocal
cd /d "%~dp0.."
if not defined JAVA_HOME (
 echo Set JAVA_HOME to a Windows x64 JDK. Run in an x64 VS 2022 Native Tools Command Prompt.
 exit /b 1
)
if not exist build\windows-native mkdir build\windows-native
if not exist resources\natives\windows-x64 mkdir resources\natives\windows-x64
cl /nologo /LD /O2 /std:c11 /I"%JAVA_HOME%\include" /I"%JAVA_HOME%\include\win32" /Fobuild\windows-native\renderer.obj native\renderer.c /link kernel32.lib user32.lib gdi32.lib /OUT:resources\natives\windows-x64\liquidglass-ui.dll
