@echo off
@setlocal

cd /d %~dp0..
set "APP_HOME=%cd%"

set "tmpDir=%APP_HOME%"
set "tmpDir=%tmpDir:\\= %"
for %%a in (%tmpDir%) do set CURRENT_FOLDER=%%a

set "SEARCH_JAR_NAME=*.jar"
for %%i in (%SEARCH_JAR_NAME%) do set APP_JAR_NAME=%%i
if "%APP_JAR_NAME%"=="" (
    echo cannot match the jar [%SEARCH_JAR_NAME%] in the folder [%APP_HOME%]
    goto end
)
set APP_JAR_FULL_NAME=%APP_HOME%\\%APP_JAR_NAME%
echo find the jar [%APP_JAR_FULL_NAME%]

set JDK_LOCATION="%APP_HOME%\\jdk"
if exist "%JDK_LOCATION%" (
    set JAVA_HOME="%JDK_LOCATION%"
)

if not defined JAVA_HOME (
    echo The JAVA_HOME environment variable is not defined correctly >&2
    goto end
)

set "JAVACMD=%JAVA_HOME%\\bin\\java.exe"
set "JPSCMD=%JAVA_HOME%\\bin\\jps.exe"

if not exist "%JAVACMD%" (
    echo cannot find java command in the directory of [%JAVA_HOME%\\bin]
    echo The JAVA_HOME environment variable is not defined correctly >&2
    echo This environment variable is needed to run this program >&2
    echo NB: JAVA_HOME should point to a JDK not a JRE >&2
    goto end
)

if not exist "%JPSCMD%" (
    echo cannot find jps command in the directory of [%JAVA_HOME%\\bin]
    echo The JAVA_HOME environment variable is not defined correctly >&2
    echo This environment variable is needed to Judge running status of this program >&2
    echo NB: JAVA_HOME should point to a JDK not a JRE >&2
    goto end
)

for /f "tokens=1" %%a in ('%JPSCMD% -v ^| findstr "\\-Dbasedir=%APP_HOME:\\=\\\\%\\\\"') do (
    set APP_PID=%%a
    goto shutdown
)
if "%APP_PID%"=="" (
    echo the project [%CURRENT_FOLDER%] is not running
    goto end
)

:shutdown
set /p INPUT_APP_PID="please input process id [%APP_PID%] to shutdown this program:"
if "%APP_PID%"=="%INPUT_APP_PID%" (
    echo Try shutdown using TASKKILL
    TASKKILL /F /PID %APP_PID%
    echo shutdown process [%APP_PID%] of the project %CURRENT_FOLDER%
    if exist "%APP_HOME%\\bin\\application.pid" (
        del /f /s /q %APP_HOME%\\bin\\application.pid
    )
) else (
    echo [%INPUT_APP_PID%] is error, the correct process id is %APP_PID%
)

:end
pause
@endlocal