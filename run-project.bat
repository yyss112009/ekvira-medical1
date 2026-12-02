@echo off
title New Ekvira Medical Chopda - Spring Boot Server (localhost:8080)
cd /d "%~dp0"

echo ==================================================================
echo   Starting New Ekvira Medical and General Stores, Chopda...
echo ==================================================================

REM Use JDK 17 (Corretto 17) so Spring Boot 3.2.5 compiles and runs reliably
if exist "C:\Users\Asus\.jdks\corretto-17.0.21\bin\java.exe" (
    set "JAVA_HOME=C:\Users\Asus\.jdks\corretto-17.0.21"
    set "PATH=%JAVA_HOME%\bin;%PATH%"
)

set "MVN_CMD=mvn"
if exist "C:\Users\Asus\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin\mvn.cmd" (
    set "MVN_CMD=C:\Users\Asus\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin\mvn.cmd"
)

echo Using JAVA_HOME: %JAVA_HOME%
echo Launching server on http://localhost:8080 ...
call "%MVN_CMD%" -o spring-boot:run
if errorlevel 1 (
    echo Offline mode failed, retrying online...
    call "%MVN_CMD%" spring-boot:run
)
pause
