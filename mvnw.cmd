@REM Maven Wrapper script for Windows
@REM Downloads Maven if not cached and runs it

@echo off
setlocal

set "MAVEN_PROJECTBASEDIR=%~dp0"
set "MAVEN_WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties"

if exist "%MAVEN_WRAPPER_PROPERTIES%" (
    for /f "tokens=1,* delims==" %%a in ('findstr "distributionUrl" "%MAVEN_WRAPPER_PROPERTIES%"') do set "DIST_URL=%%b"
)

if not defined DIST_URL set "DIST_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip"

set "MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.9"
set "MAVEN_CMD="

for /r "%MAVEN_HOME%" %%f in (mvn.cmd) do (
    if exist "%%f" set "MAVEN_CMD=%%f"
)

if not defined MAVEN_CMD (
    echo Downloading Maven from %DIST_URL%
    mkdir "%MAVEN_HOME%" 2>nul
    powershell -Command "Invoke-WebRequest -Uri '%DIST_URL%' -OutFile '%MAVEN_HOME%\maven.zip'"
    powershell -Command "Expand-Archive -Path '%MAVEN_HOME%\maven.zip' -DestinationPath '%MAVEN_HOME%' -Force"
    del "%MAVEN_HOME%\maven.zip"
    for /r "%MAVEN_HOME%" %%f in (mvn.cmd) do (
        if exist "%%f" set "MAVEN_CMD=%%f"
    )
)

if not exist "%MAVEN_CMD%" (
    echo Error: Could not find mvn.cmd in %MAVEN_HOME%
    exit /b 1
)

"%MAVEN_CMD%" %*
