@echo off
REM Simple helper to run the built jar on Windows (from project root)
REM Assumes you built the shaded jar with `mvn clean package`

set JAR=target\expensetracker-1.0-SNAPSHOT-shaded.jar

if not exist "%JAR%" (
  echo Jar not found: %JAR%
  echo Build first: mvn clean package
  pause
  exit /b 1
)

java -jar "%JAR%"