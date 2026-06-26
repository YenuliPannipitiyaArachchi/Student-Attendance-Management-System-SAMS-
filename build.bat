@echo off
REM Build SAMS project with Maven
cd /d "%~dp0"
call mvn clean compile -DskipTests
pause
