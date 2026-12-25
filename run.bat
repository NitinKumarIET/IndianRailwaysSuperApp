@echo off
title Indian Railways SuperApp - RailPulse Enterprise Operations Suite
echo ==============================================================================
echo        INDIAN RAILWAYS SUPERAPP - RAILPULSE ENTERPRISE OPERATIONS SUITE
echo ==============================================================================
echo Launching unified application...
echo.

cd /d "%~dp0"
call mvn javafx:run

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Application exited with error code %ERRORLEVEL%.
    pause
)
