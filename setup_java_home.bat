@echo off
setlocal enabledelayedexpansion

:: Check if JAVA_HOME is already set
if not "%JAVA_HOME%"=="" (
    echo JAVA_HOME is already set to: %JAVA_HOME%
    echo If you need to change it, please do so in your system environment variables.
    pause
    exit /b 0
)

:: Try to find Java installation
echo Searching for Java installation...
for /f "tokens=*" %%i in ('where /r "C:\Program Files\Java" java.exe 2^>nul') do (
    set "java_path=%%~dpi"
    if "!java_path:~-5!"=="\bin\" (
        set "JAVA_HOME=!java_path:~0,-4!"
        echo Found Java installation at: !JAVA_HOME!
        goto :set_java_home
    )
)

:manual_input
set /p JAVA_HOME="Java not found automatically. Please enter the path to your JDK (e.g., C:\Program Files\Java\jdk-21): "
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo Invalid Java path. Please try again.
    goto :manual_input
)

:set_java_home
echo Setting JAVA_HOME to: %JAVA_HOME%
setx JAVA_HOME "%JAVA_HOME%" /M
setx PATH "%PATH%;%JAVA_HOME%\bin" /M

echo.
echo Environment variables set successfully!
echo Please restart any open command prompts for the changes to take effect.
pause
