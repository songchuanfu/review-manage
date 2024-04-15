@echo off

setlocal enabledelayedexpansion

cd /d "%~dp0.."
set "APP_HOME=%cd%"

for /d %%i in ("%APP_HOME%") do (
    set "APP_NAME=%%~nxi"
)

set "APP_JAR_NAME="
set /a "JAR_NUM=0"
for /f "delims=" %%i in ('dir /a-d/b "." ^| findstr "..*[.]jar$"') do (
    if exist "%%i" (
        set "APP_JAR_NAME=%%i"
        set /a "JAR_NUM+=1"
    )
)
if "%JAR_NUM%"=="0" (
    echo doesn't match the jar file in the folder [%APP_HOME%],cannot stop service.
    goto end
) else (
    if not "%JAR_NUM%"=="1" (
        echo match multiple jar file in the folder [%APP_HOME%],cannot stop service.
        goto end
    )
)

set "APP_JAR_FULL_NAME=%APP_HOME%\%APP_JAR_NAME%"
echo find the jar [%APP_JAR_FULL_NAME%]

set "JDK_LOCATION=%APP_HOME%\jdk"
if exist "%JDK_LOCATION%" (
    set "JAVA_HOME=%JDK_LOCATION%"
)

if not defined JAVA_HOME (
    echo The JAVA_HOME environment variable is not defined correctly >&2
    goto end
)

set "JAVACMD=%JAVA_HOME%\bin\java.exe"
set "JPSCMD=%JAVA_HOME%\bin\jps.exe"

if not exist "%JAVACMD%" (
    echo cannot find java command in the directory of [%JAVA_HOME%\bin]
    echo The JAVA_HOME environment variable is not defined correctly >&2
    echo This environment variable is needed to run this program >&2
    echo NB: JAVA_HOME should point to a JDK not a JRE >&2
    goto end
)

if not exist "%JPSCMD%" (
    echo cannot find jps command in the directory of [%JAVA_HOME%\bin]
    echo The JAVA_HOME environment variable is not defined correctly >&2
    echo This environment variable is needed to Judge running status of this program >&2
    echo NB: JAVA_HOME should point to a JDK not a JRE >&2
    goto end
)

cd /d "%JAVA_HOME%\bin"

for /f "tokens=1" %%a in ('jps -v ^| findstr "\-Dbasedir=%APP_HOME:\=\\%\\"') do (
    set "APP_PID=%%a"
    goto shutdown
)
if "%APP_PID%"=="" (
    echo the project [%APP_NAME%] is not running
    goto end
)

:shutdown
set /p INPUT_APP_PID="please input process id [%APP_PID%] to shutdown this program:"
if "%APP_PID%"=="%INPUT_APP_PID%" (
    cd /d "%APP_HOME%"
    echo Try shutdown using TASKKILL
    TASKKILL /F /PID "%APP_PID%"
    echo shutdown process [%APP_PID%] of the project %APP_NAME%
    if exist "%APP_HOME%\bin\application.pid" (
        del /f /s /q "%APP_HOME%\bin\application.pid"
    )
) else (
    echo [%INPUT_APP_PID%] is error, the correct process id is %APP_PID%
)

:end
pause
