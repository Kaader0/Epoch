@echo off
rem Epoch test launcher: rebuilds the mods you changed, then starts Minecraft (NeoForge 1.21.1) with every
rem mod plus the jars in addons\, straight into the "Epoch Test" world. Same as "Epoch Client" in IntelliJ.
cd /d "%~dp0epoch-core"
if not defined JAVA_HOME if exist "%USERPROFILE%\.jdks\corretto-21.0.11" set "JAVA_HOME=%USERPROFILE%\.jdks\corretto-21.0.11"
call gradlew.bat runClient
pause
