@echo off
echo ============================================
echo  Tour Package Booking System
echo ============================================
echo.
echo [Step 1] Make sure you have run sql/tourbooking_mysql.sql
echo          in MySQL Workbench before continuing.
echo [Step 2] Make sure db.password in db.properties is correct.
echo.
echo Building and launching...
mvn clean javafx:run
pause
