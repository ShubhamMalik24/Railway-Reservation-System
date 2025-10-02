@echo off
title Railway Reservation System
color 0A

echo ========================================
echo    Railway Reservation System
echo ========================================
echo.

echo [1/4] Checking Java installation...
java -version
if %ERRORLEVEL% neq 0 (
    echo ERROR: Java not found! Please install Java 17 or higher.
    pause
    exit /b 1
)
echo ✓ Java is installed

echo.
echo [2/4] Cleaning previous builds...
call mvn clean -q
if %ERRORLEVEL% neq 0 (
    echo ERROR: Maven clean failed!
    pause
    exit /b 1
)
echo ✓ Clean successful

echo.
echo [3/4] Compiling the application...
call mvn compile -q
if %ERRORLEVEL% neq 0 (
    echo ERROR: Compilation failed!
    echo Running with verbose output...
    call mvn compile
    pause
    exit /b 1
)
echo ✓ Compilation successful

echo.
echo [4/4] Starting Spring Boot application...
echo.
echo ========================================
echo   Server starting on: http://localhost:1134
echo   Admin Panel: http://localhost:1134/admin.html
echo   Login Page: http://localhost:1134/auth.html
echo   Test Page: http://localhost:1134/test.html
echo ========================================
echo.
echo Default Login Credentials:
echo   Admin: admin@railway.com / admin123
echo   User:  user@railway.com / user123
echo.
echo Press Ctrl+C to stop the server
echo ========================================
echo.

call mvn spring-boot:run

echo.
echo Server stopped.
pause
