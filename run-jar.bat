@echo off
title Indian Railways SuperApp - RailPulse Enterprise Operations Suite (Fat JAR)
echo ==============================================================================
echo        INDIAN RAILWAYS SUPERAPP - RAILPULSE ENTERPRISE OPERATIONS SUITE
echo ==============================================================================
echo Launching standalone Shaded Fat JAR...
echo.

cd /d "%~dp0"
if not exist "target\IndianRailwaysSuperApp-1.0.0.jar" (
    echo Building standalone package...
    call mvn clean package -DskipTests
)

java -jar target\IndianRailwaysSuperApp-1.0.0.jar

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Application exited with error code %ERRORLEVEL%.
    pause
)
