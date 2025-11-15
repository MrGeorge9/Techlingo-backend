@echo off
echo Starting Techlingo Backend...
echo.
echo NOTE: Passwords are now plain text (no BCrypt)
echo Admin credentials: admin@techlingo.sk / admin123
echo.

cd /d %~dp0

if exist mvnw.cmd (
    echo Using Maven Wrapper...
    call mvnw.cmd spring-boot:run
) else if exist pom.xml (
    echo Using system Maven...
    call mvn spring-boot:run
) else (
    echo ERROR: No Maven found!
    pause
    exit /b 1
)
