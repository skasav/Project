@echo off
REM Build verification script for Credit Bureau Platform (Windows)
REM Usage: build.cmd [clean|package|install|test]

setlocal enabledelayedexpansion

set BUILD_CMD=%1
if "!BUILD_CMD!"=="" set BUILD_CMD=clean install

echo ======================================
echo Credit Bureau Platform - Build Script
echo ======================================
echo.
echo Build Command: mvn !BUILD_CMD! -DskipTests
echo.

REM Check Maven installed
where mvn >nul 2>nul
if errorlevel 1 (
    echo ERROR: Maven not found. Please install Maven 3.8+ and add to PATH
    pause
    exit /b 1
)

REM Check Java installed
where java >nul 2>nul
if errorlevel 1 (
    echo ERROR: Java not found. Please install Java 17+ and add to PATH
    pause
    exit /b 1
)

echo Running Maven build...
echo ======================================
echo.

REM Run Maven build
call mvn %BUILD_CMD% -DskipTests

if errorlevel 1 (
    echo.
    echo ======================================
    echo X BUILD FAILED
    echo ======================================
    echo.
    echo Please check the errors above and try again
    pause
    exit /b 1
) else (
    echo.
    echo ======================================
    echo BUILD SUCCESSFUL
    echo ======================================
    echo.
    echo Next steps:
    echo   1. Start Docker containers:    docker-compose up --build
    echo   2. Or start services locally:  cd customer-service ^&^& mvn spring-boot:run
    echo   3. Access API Gateway:         http://localhost:8080
    echo   4. View Eureka Dashboard:      http://localhost:8761
    echo.
    pause
    exit /b 0
)

