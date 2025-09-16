@echo off
setlocal enabledelayedexpansion

:: Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo Maven not found. Installing Maven...
    call install_maven.bat
    if %ERRORLEVEL% NEQ 0 (
        echo Failed to install Maven. Please install it manually from https://maven.apache.org/download.cgi
        pause
        exit /b 1
    )
    echo Please restart this script after Maven installation completes.
    pause
    exit /b 0
)

echo Building project with Maven...
call mvn clean install
if %ERRORLEVEL% NEQ 0 (
    echo Build failed. Please check the error messages above.
    pause
    exit /b 1
)

echo Running application...
java --module-path "%USERPROFILE%\.m2\repository\org\openjfx\javafx-controls\21.0.1\javafx-controls-21.0.1-win.jar;%USERPROFILE%\.m2\repository\org\openjfx\javafx-fxml\21.0.1\javafx-fxml-21.0.1-win.jar;%USERPROFILE%\.m2\repository\org\openjfx\javafx-web\21.0.1\javafx-web-21.0.1-win.jar;%USERPROFILE%\.m2\repository\org\openjfx\javafx-graphics\21.0.1\javafx-graphics-21.0.1-win.jar;%USERPROFILE%\.m2\repository\org\openjfx\javafx-base\21.0.1\javafx-base-21.0.1-win.jar" ^
     --add-modules javafx.controls,javafx.fxml,javafx.web ^
     -cp "target/classes" ^
     com.biblequiz.Main

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo If you see module-related errors, please try these steps:
    echo 1. Download JavaFX SDK from: https://gluonhq.com/products/javafx/
    echo 2. Extract it to C:\javafx-sdk-21.0.1
    echo 3. Run setup_java_home.bat to set JAVA_HOME
    echo 4. Try running this script again
)

pause
