@echo off
set "PROJECT_ROOT=%~dp0"
set "TOOLS_DIR=%PROJECT_ROOT%tools"
set "LOCAL_JAVA=%TOOLS_DIR%\jdk"
set "LOCAL_MAVEN=%TOOLS_DIR%\maven"

echo Checking environment...

:: Check for local tools
if exist "%LOCAL_JAVA%" (
    echo [INFO] Using local JDK from %LOCAL_JAVA%
    set "JAVA_HOME=%LOCAL_JAVA%"
    set "PATH=%LOCAL_JAVA%\bin;%PATH%"
)

if exist "%LOCAL_MAVEN%" (
    echo [INFO] Using local Maven from %LOCAL_MAVEN%
    set "MAVEN_HOME=%LOCAL_MAVEN%"
    set "PATH=%LOCAL_MAVEN%\bin;%PATH%"
)

:: Verify Java
call java -version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Java is not installed or not found.
    echo [INFO] Please run setup_env.ps1 to download portable tools.
    pause
    exit /b 1
)

:: Verify Maven
call mvn -version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Maven is not installed or not found.
    echo [INFO] Please run setup_env.ps1 to download portable tools.
    pause
    exit /b 1
)

echo.
echo Building and Running Secure Web Application...
call mvn clean install
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Build Failed!
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo Build Successful. Starting Jetty Server...
echo Access the application at: http://localhost:8080/
call mvn jetty:run
