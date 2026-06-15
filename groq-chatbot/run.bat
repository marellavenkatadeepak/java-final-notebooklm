@echo off
:: ============================================================
:: Groq Chatbot - One-Click Build & Run Script
:: ============================================================
:: This script sets up portable Java 17 + Maven if needed,
:: builds the fat JAR, and launches the chatbot.
:: No admin rights required.
:: ============================================================

setlocal EnableDelayedExpansion

set "ROOT=C:\BokaChoda\java"
set "TOOLS=%ROOT%\tools"
set "JDK=%TOOLS%\jdk17"
set "MVN=%TOOLS%\maven"
set "PROJECT=%ROOT%\groq-chatbot"

:: -- Check for existing Java --
where java >nul 2>&1
if %errorlevel% == 0 (
    echo [OK] Found Java in PATH
    goto :check_mvn
)

:: Try Android Studio's bundled JBR (Java 21)
if exist "C:\Program Files\Android\Android Studio\jbr\bin\java.exe" (
    echo [OK] Using Android Studio JBR (Java 21)
    set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
    set "PATH=C:\Program Files\Android\Android Studio\jbr\bin;%PATH%"
    goto :check_mvn
)

:: Try portable JDK
if exist "%JDK%\bin\java.exe" (
    echo [OK] Using portable JDK at %JDK%
    set "JAVA_HOME=%JDK%"
    set "PATH=%JDK%\bin;%PATH%"
    goto :check_mvn
)

echo [ERROR] Java not found!
echo.
echo Please install Java 17 from one of these sources:
echo   https://adoptium.net/temurin/releases/?version=17
echo   https://www.microsoft.com/openjdk
echo.
echo Extract the zip to: %JDK%
echo Then re-run this script.
pause
exit /b 1

:check_mvn
:: -- Check for existing Maven --
where mvn >nul 2>&1
if %errorlevel% == 0 (
    echo [OK] Found Maven in PATH
    goto :build
)

if exist "%MVN%\bin\mvn.cmd" (
    echo [OK] Using portable Maven at %MVN%
    set "M2_HOME=%MVN%"
    set "PATH=%MVN%\bin;%PATH%"
    goto :build
)

echo [ERROR] Maven not found!
echo.
echo Please download Maven 3.9.x from: https://maven.apache.org/download.cgi
echo Extract to: %MVN%
echo (The bin\mvn.cmd should be at %MVN%\bin\mvn.cmd)
echo.
pause
exit /b 1

:build
echo.
echo [BUILD] Compiling groq-chatbot...
cd /d "%PROJECT%"
call mvn clean package -q
if %errorlevel% neq 0 (
    echo [FAIL] Build failed. Check errors above.
    pause
    exit /b 1
)
echo [OK] Build successful!

:run
echo.
echo ============================================================
echo   Starting Groq AI Chatbot...
echo   Type /help for commands, /exit to quit
echo ============================================================
echo.
java -jar "%PROJECT%\target\groq-chatbot-1.0.0.jar"
pause
