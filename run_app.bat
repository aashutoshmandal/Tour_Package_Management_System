@echo off
echo ============================================
echo  Tour Package Booking System
echo ============================================
echo.
cd "C:\Users\A S U S\Downloads\TourBookingSystem (2)\TourBookingSystem"
if errorlevel 1 (
    echo ERROR: Could not find project directory
    pause
    exit /b 1
)
echo Running from: %cd%
echo.
echo Starting application...
mvn clean javafx:run
echo.
echo Application finished.
pause