@echo off
REM Playwright Framework Build and Test Script for Windows

echo ==========================================
echo Enterprise Playwright Framework Setup
echo ==========================================

REM Check Java version
echo Checking Java version...
java -version

REM Check Maven version  
echo Checking Maven version...
mvn -version

REM Install Playwright browsers
echo Installing Playwright browsers...
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"

REM Clean and compile
echo Compiling project...
mvn clean compile test-compile

REM Run tests
echo Running test suite...
mvn clean test

REM Generate Allure report
echo Generating Allure report...
mvn allure:report

echo ==========================================
echo Test execution completed!
echo Reports available in: target\allure-results
echo To view report: mvn allure:serve
echo ==========================================

pause
