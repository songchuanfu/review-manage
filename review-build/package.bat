@echo off

setlocal enabledelayedexpansion

title 基于统一开发平台CSP的业务系统项目构建
Color 0A

cd /d %~dp0
rem 设置项目的构建工程路径
set "BUILD_PROJECT_DIR=%CD%"

rem 脚本文件名称
set "SCRIPT_FILE_NAME=build.bat"

rem 是否清理构建:1-是,0-否
set "CLEAN_FLAG=1"

rem 函数功能代码
set "FUNCTION_CODE="

rem 子工程名称
set "MODULE_NAME="

rem 微服务可清空主路径工程
set "MAIN_PROJECT_DIR="

rem 是否启用资源目录过滤:1-是,0-否
set "RESOURCE_FILTER_FLAG=1"

rem 设置构建的版本号
set "RELEASE_VERSION="

rem 获取命令行参数
set "FUNCTION_CODE_INDEX=-1"
set "MODULE_NAME_INDEX=-1"
set "RELEASE_VERSION_INDEX=-1"

set i=0
for %%a in (%*) do (
  if "%%a" == "-f" ( set /a FUNCTION_CODE_INDEX=!i!+1 )
  if "%%a" == "-m" ( set /a MODULE_NAME_INDEX=!i!+1 )
  if "%%a" == "-v" ( set /a RELEASE_VERSION_INDEX=!i!+1 )
  set /a i+=1
)

set i=0
for %%a in (%*) do (
  if %FUNCTION_CODE_INDEX% == !i! ( 
    set "FUNCTION_CODE=%%a"
    set "FUNCTION_CODE=!FUNCTION_CODE:"=!"
  )
  if %MODULE_NAME_INDEX% == !i! ( 
    set "MODULE_NAME=%%a"
    set "MODULE_NAME=!MODULE_NAME:"=!"
  )
  if %RELEASE_VERSION_INDEX% == !i! ( 
    set "RELEASE_VERSION=%%a"
    set "RELEASE_VERSION=!RELEASE_VERSION:"=!"
  )
  set /a i+=1
)


:init
cls
if "%FUNCTION_CODE%"=="" (
  echo 功能代码为空，请通过参数-f传入
  exit
)
rem 11.修改pom版本号
if "%FUNCTION_CODE%"=="11" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -v "%RELEASE_VERSION%"
)
rem 21.清理项目
if "%FUNCTION_CODE%"=="21" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%"
)
if "%FUNCTION_CODE%"=="22" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -m "%MODULE_NAME%" -c "%CLEAN_FLAG%" -r "%RESOURCE_FILTER_FLAG%"
)
if "%FUNCTION_CODE%"=="23" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -m "%MODULE_NAME%" -c "%CLEAN_FLAG%" -r "%RESOURCE_FILTER_FLAG%"
)
if "%FUNCTION_CODE%"=="24" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -m "%MODULE_NAME%" -c "%CLEAN_FLAG%" -r "%RESOURCE_FILTER_FLAG%"
)
if "%FUNCTION_CODE%"=="25" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -m "%MODULE_NAME%" -c "%CLEAN_FLAG%" -r "%RESOURCE_FILTER_FLAG%"
)
if "%FUNCTION_CODE%"=="26" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -m "%MODULE_NAME%" -c "%CLEAN_FLAG%"
)

if "%FUNCTION_CODE%"=="31" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -m "%MODULE_NAME%" -c "%CLEAN_FLAG%"
)
if "%FUNCTION_CODE%"=="32" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -m "%MODULE_NAME%" -c "%CLEAN_FLAG%"
)
if "%FUNCTION_CODE%"=="33" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -m "%MODULE_NAME%" -v "%RELEASE_VERSION%"
)
if "%FUNCTION_CODE%"=="34" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -v "%RELEASE_VERSION%" -c "%CLEAN_FLAG%"
)
if "%FUNCTION_CODE%"=="35" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -v "%RELEASE_VERSION%" -c "%CLEAN_FLAG%"
)
if "%FUNCTION_CODE%"=="36" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -v "%RELEASE_VERSION%" -c "%CLEAN_FLAG%"
)

if "%FUNCTION_CODE%"=="41" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%"
)
if "%FUNCTION_CODE%"=="42" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -v "%RELEASE_VERSION%"
)
if "%FUNCTION_CODE%"=="43" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -v "%RELEASE_VERSION%"
)
if "%FUNCTION_CODE%"=="44" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%" -l "%MAIN_PROJECT_DIR%" -v "%RELEASE_VERSION%"
)
if "%FUNCTION_CODE%"=="0" (
  call "%BUILD_PROJECT_DIR%\%SCRIPT_FILE_NAME%" -f "%FUNCTION_CODE%"
)
echo 输入有误，请重新选择&pause&cls&%0
goto :eof
