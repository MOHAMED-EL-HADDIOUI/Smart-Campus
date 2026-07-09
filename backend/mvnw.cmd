@REM Maven Wrapper startup script for Windows

@echo off
setlocal

set "MAVEN_PROJECTBASEDIR=%~dp0"

set "MAVEN_WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties"
set "MAVEN_WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"

@REM Download Maven Wrapper if it doesn't exist
if not exist "%MAVEN_WRAPPER_JAR%" (
    echo Downloading Maven Wrapper...
    for /f "tokens=1,* delims==" %%a in ('findstr /i "wrapperUrl" "%MAVEN_WRAPPER_PROPERTIES%"') do (
        set "DOWNLOAD_URL=%%b"
    )
    curl -fsSL "%DOWNLOAD_URL%" -o "%MAVEN_WRAPPER_JAR%"
)

@REM Execute Maven Wrapper
java ^
    %MAVEN_OPTS% ^
    -classpath "%MAVEN_WRAPPER_JAR%" ^
    org.apache.maven.wrapper.MavenWrapperMain ^
    %*

endlocal
