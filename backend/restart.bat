@echo off
echo Stopping any existing Java processes...
taskkill /F /IM java.exe /T >nul 2>&1

echo Cleaning and compiling...
call mvn clean compile

echo Starting Spring Boot application...
call mvn spring-boot:run

pause
