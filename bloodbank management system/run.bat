@echo off
title Blood Bank Management System

echo ============================================
echo  Blood Bank Management System
echo ============================================
echo.

REM Check Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH.
    echo Please install Java 17 from: https://adoptium.net/temurin/releases/
    pause
    exit /b 1
)

REM Check mysql-connector jar
if not exist "lib\mysql-connector-j.jar" (
    echo ERROR: MySQL JDBC driver not found!
    echo.
    echo Please download mysql-connector-j-8.x.jar from:
    echo https://dev.mysql.com/downloads/connector/j/
    echo.
    echo Then rename it to: mysql-connector-j.jar
    echo And place it in the "lib" folder next to this file.
    pause
    exit /b 1
)

echo [1/2] Compiling Java source files...
if not exist "out" mkdir out

javac -cp "lib\mysql-connector-j.jar" -d out -sourcepath src ^
    src\com\bloodbank\db\DBConnection.java ^
    src\com\bloodbank\model\Donor.java ^
    src\com\bloodbank\model\BloodStock.java ^
    src\com\bloodbank\model\BloodRequest.java ^
    src\com\bloodbank\model\BloodDonation.java ^
    src\com\bloodbank\dao\DonorDAO.java ^
    src\com\bloodbank\dao\BloodStockDAO.java ^
    src\com\bloodbank\dao\BloodRequestDAO.java ^
    src\com\bloodbank\dao\BloodDonationDAO.java ^
    src\com\bloodbank\ui\MainFrame.java ^
    src\com\bloodbank\ui\DashboardPanel.java ^
    src\com\bloodbank\ui\DonorsPanel.java ^
    src\com\bloodbank\ui\StockPanel.java ^
    src\com\bloodbank\ui\RequestsPanel.java ^
    src\com\bloodbank\ui\DonationsPanel.java

if %errorlevel% neq 0 (
    echo.
    echo COMPILE ERROR — check the output above.
    pause
    exit /b 1
)

echo [2/2] Launching Blood Bank System...
echo.

java -cp "out;lib\mysql-connector-j.jar" com.bloodbank.ui.MainFrame

pause
