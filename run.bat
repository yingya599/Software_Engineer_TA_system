@echo off
REM Build & run the SmartTA Recruitment System via Maven Wrapper.
REM Requires JDK 11+.

set "JAVA_EXE=java"
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" (
        set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
    )
)

call "%~dp0mvnw.cmd" -q -DskipTests package
if errorlevel 1 (
    echo Build failed.
    pause
    exit /b 1
)

"%JAVA_EXE%" -jar "%~dp0target\smartta-recruitment-system-1.0-SNAPSHOT-jar-with-dependencies.jar"

pause