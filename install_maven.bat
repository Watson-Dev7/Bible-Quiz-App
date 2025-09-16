@echo off
echo Downloading Maven...
powershell -Command "(New-Object System.Net.WebClient).DownloadFile('https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip', 'maven.zip')"

echo Extracting Maven...
powershell -Command "Expand-Archive -Path maven.zip -DestinationPath . -Force"

echo Adding Maven to system PATH...
setx PATH "%CD%\apache-maven-3.9.6\bin;%PATH%" /M

echo Maven has been installed. Please restart any open command prompts.
del maven.zip
pause
