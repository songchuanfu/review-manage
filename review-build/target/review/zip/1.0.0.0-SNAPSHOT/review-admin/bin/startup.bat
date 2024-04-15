@REM ----------------------------------------------------------------------------
@REM  Copyright 2001-2006 The Apache Software Foundation.
@REM
@REM  Licensed under the Apache License, Version 2.0 (the "License");
@REM  you may not use this file except in compliance with the License.
@REM  You may obtain a copy of the License at
@REM
@REM       http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM  Unless required by applicable law or agreed to in writing, software
@REM  distributed under the License is distributed on an "AS IS" BASIS,
@REM  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
@REM  See the License for the specific language governing permissions and
@REM  limitations under the License.
@REM ----------------------------------------------------------------------------
@REM
@REM   Copyright (c) 2001-2006 The Apache Software Foundation.  All rights
@REM   reserved.

@echo off

setlocal enabledelayedexpansion

set "MAIN_CLASS=com.yirong.review.ReviewAdminApplication"
set "EXTRA_JVM_ARGUMENTS=-server -Xms1024M -Xmx1024M -Xss512k -XX:MetaspaceSize=256M -XX:MaxMetaspaceSize=256M -XX:+UseG1GC -Dspring.profiles.active=prod"
set "ERROR_CODE=0"

:init
@REM Decide how to startup depending on the version of windows

@REM -- Win98ME
if NOT "%OS%"=="Windows_NT" goto Win9xArg

@REM set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" @setlocal

@REM -- 4NT shell
if "%eval[2+2]" == "4" goto 4NTArgs

@REM -- Regular WinNT shell
set CMD_LINE_ARGS=%*
goto WinNTGetScriptDir

@REM The 4NT Shell from jp software
:4NTArgs
set CMD_LINE_ARGS=%$
goto WinNTGetScriptDir

:Win9xArg
@REM Slurp the command line arguments.  This loop allows for an unlimited number
@REM of arguments (up to the command line limit, anyway).
set CMD_LINE_ARGS=
:Win9xApp
if %1a==a goto Win9xGetScriptDir
set CMD_LINE_ARGS=%CMD_LINE_ARGS% %1
shift
goto Win9xApp

:Win9xGetScriptDir
set SAVEDIR=%CD%
%0\
cd %0\..\..
set "APP_HOME=%CD%"
cd %SAVEDIR%
set SAVE_DIR=
goto repoSetup

:WinNTGetScriptDir
cd /d "%~dp0.."
set "APP_HOME=%cd%"

:repoSetup
set REPO=

for /d %%i in ("%APP_HOME%") do (
    set "APP_NAME=%%~nxi"
)

title %APP_NAME%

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

@REM Reaching here means variables are defined and arguments have been captured
:endInit

cd /d "%JAVA_HOME%\bin"

for /f "tokens=1" %%a in ('jps -v ^| findstr "\-Dbasedir=%APP_HOME:\=\\%\\"') do (
    echo the project [%APP_NAME%] is already running in process [%%a].
    goto end
)

set "APP_BIN_DIR=%APP_HOME%\bin"
set "APP_CONF_DIR=%APP_HOME%\conf"
set "APP_LOG_DIR=%APP_HOME%\logs"
set "APP_LIB_DIR=%APP_HOME%\lib"
set "APP_CLASSES_DIR=%APP_HOME%\classes"
set "APP_TMP_DIR=%APP_HOME%\tmp"
set "APP_LOG_FILENAME=%APP_NAME%-%date:~0,4%%date:~5,2%%date:~8,2%-%time:~0,2%%time:~3,2%.log"

for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set "JAVA_VERSION=%%g"
)
set JAVA_VERSION=%JAVA_VERSION:"=%
for /f "delims=. tokens=1" %%v in ("%JAVA_VERSION%") do (
    set "JAVA_MAJOR_VERSION=%%v"
)

cd /d "%APP_HOME%"

set "JAVA_OPTS=%JAVA_OPTS% %EXTRA_JVM_ARGUMENTS%"
if %JAVA_MAJOR_VERSION% lss 9 (
    set "JAVA_OPTS=!JAVA_OPTS! -Xloggc:"%APP_LOG_DIR%\gc.log" -verbose:gc -XX:+PrintGCDetails -XX:+PrintGCDateStamps -XX:+PrintGCTimeStamps -XX:+UseGCLogFileRotation -XX:NumberOfGCLogFiles=10 -XX:GCLogFileSize=100M"
) else (
    set "JAVA_OPTS=!JAVA_OPTS! -Xlog:gc*,gc+ref=debug,gc+heap=debug,gc+age=trace,gc+ergo*=trace:file="%APP_LOG_DIR%\gc.log":tags,uptime,time,level:filecount=10,filesize=100m"
)
set "JAVA_OPTS=%JAVA_OPTS% -Dfile.encoding=UTF-8 -Dcsp.osType=windows"
set "JAVA_OPTS=%JAVA_OPTS% -Dcsp.logging.file.path="%APP_LOG_DIR%" -Dcsp.logging.file.encoding=UTF-8 -Dcsp.logging.console.encoding=gbk"
set "JAVA_OPTS=%JAVA_OPTS% -Dspring.pid.file="%APP_BIN_DIR%\application.pid""

echo APP_HOME:%APP_HOME%
echo APP_BIN_DIR:%APP_BIN_DIR%
echo APP_CLASSES_DIR:%APP_CLASSES_DIR%
echo APP_CONF_DIR:%APP_CONF_DIR%
echo APP_LIB_DIR:%APP_LIB_DIR%
echo APP_LOG_DIR:%APP_LOG_DIR%
echo APP_TMP_DIR:%APP_TMP_DIR%

if "%APP_JAR_NAME:~-9%"=="-boot.jar" (
    set "CSP_SPRING_BOOT_OPTS="
    set "CSP_LOADER_PATH="
    if exist "%APP_CONF_DIR%" (
        @REM PS:the value of spring.config.location is must endwith "/".
        set "CSP_SPRING_BOOT_OPTS=!CSP_SPRING_BOOT_OPTS! -Dspring.config.additional-location="%APP_CONF_DIR%/""
        set "CSP_LOADER_PATH=!CSP_LOADER_PATH!,%APP_CONF_DIR%"
    )
    if exist "%APP_CLASSES_DIR%" (
        set "CSP_LOADER_PATH=!CSP_LOADER_PATH!,%APP_CLASSES_DIR%"
    )
    if exist "%APP_LIB_DIR%" (
        set "CSP_LOADER_PATH=!CSP_LOADER_PATH!,%APP_LIB_DIR%"
    )
    if not "!CSP_LOADER_PATH!"=="" (
        set "CSP_LOADER_PATH=!CSP_LOADER_PATH:~1!"
    )
    echo "%JAVACMD%" -Dbasedir="%APP_HOME%\" %JAVA_OPTS% !CSP_SPRING_BOOT_OPTS! -Dloader.path="!CSP_LOADER_PATH!" -jar "%APP_JAR_FULL_NAME%" %CMD_LINE_ARGS%
    "%JAVACMD%" -Dbasedir="%APP_HOME%\\" %JAVA_OPTS% !CSP_SPRING_BOOT_OPTS! -Dloader.path="!CSP_LOADER_PATH!" -jar "%APP_JAR_FULL_NAME%" %CMD_LINE_ARGS%
) else (
    set "CSP_CLASSPATH="
    if exist "%APP_CONF_DIR%" (
        set "CSP_CLASSPATH=!CSP_CLASSPATH!;%APP_CONF_DIR%\"
    )
    if exist "%APP_CLASSES_DIR%" (
        set "CSP_CLASSPATH=!CSP_CLASSPATH!;%APP_CLASSES_DIR%\"
    )
    set "CSP_CLASSPATH=!CSP_CLASSPATH!;%APP_JAR_FULL_NAME%"
    if exist "%APP_LIB_DIR%" (
        set "CSP_CLASSPATH=!CSP_CLASSPATH!;%APP_LIB_DIR%\*"
    )
    if not "!CSP_CLASSPATH!"=="" (
        set "CSP_CLASSPATH=!CSP_CLASSPATH:~1!"
    )
    echo "%JAVACMD%" -Dbasedir="%APP_HOME%\" %JAVA_OPTS% -classpath !CSP_CLASSPATH! %MAIN_CLASS% %CMD_LINE_ARGS%
    "%JAVACMD%" -Dbasedir="%APP_HOME%\\" %JAVA_OPTS% -classpath "!CSP_CLASSPATH!" %MAIN_CLASS% %CMD_LINE_ARGS%
)

if %ERRORLEVEL% NEQ 0 goto error
goto end

:error
if "%OS%"=="Windows_NT" @endlocal
set ERROR_CODE=%ERRORLEVEL%

:end
@REM set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" goto endNT

@REM For old DOS remove the set variables from ENV - we assume they were not set
@REM before we started - at least we don't leave any baggage around
set CMD_LINE_ARGS=
goto postExec

:endNT
@REM If error code is set to 1 then the endlocal was done already in :error.
if %ERROR_CODE% EQU 0 @endlocal


:postExec

if "%FORCE_EXIT_ON_ERROR%" == "on" (
  if %ERROR_CODE% NEQ 0 exit %ERROR_CODE%
)

exit /B %ERROR_CODE%
