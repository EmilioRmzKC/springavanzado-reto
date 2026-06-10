@REM Maven wrapper for Windows
@echo off

setlocal enabledelayedexpansion

set WRAPPER_TIMEOUT=900

for %%x in (%JAVA_HOME%\bin\java.exe) do (
    set JAVA_EXE=%%~$PATH:x
)
if defined JAVA_EXE goto init

echo Error: JAVA_HOME is not set and no 'java' command could be found in your PATH.
echo.
echo Please set the JAVA_HOME variable in your environment to match the
echo location of your Java installation.
goto error

:init
for /f "tokens=3" %%i in ('java -version 2^>^&1 ^| findstr /R "version"') do set JAVA_VERSION=%%i

if not exist "%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.6" (
    echo Descargando Maven...
    powershell -Command "Invoke-WebRequest -Uri https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip -OutFile %USERPROFILE%\.m2\wrapper\apache-maven-3.9.6-bin.zip"
    powershell -Command "Expand-Archive -Path %USERPROFILE%\.m2\wrapper\apache-maven-3.9.6-bin.zip -DestinationPath %USERPROFILE%\.m2\wrapper\dists"
)

set MVN_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.6\bin
set PATH=%MVN_HOME%;%PATH%

call mvn.cmd %*
if errorlevel 1 goto error
goto end

:error
exit /b 1

:end
endlocal
