@echo off

setlocal enabledelayedexpansion

title 基于统一开发平台CSP的业务系统项目构建
Color 0A

cd /d "%~dp0"
rem 设置项目的构建工程路径
set "BUILD_PROJECT_DIR=%CD%"

rem 脚本文件名称
set "SCRIPT_FILE_NAME=build.bat"

rem nexus的默认配置信息
set "DEFAULT_NEXUS_URL=http://192.168.11.140:8081"
set "DEFAULT_NEXUS_USERNAME=admin
set "DEFAULT_NEXUS_PASSWORD=123456"

rem 应用的前缀
set "APP_ID=csp"

rem 设置项目部署包打包输出目录
set "ASSEMBLY_OUTPUT_DIRECTORY=%BUILD_PROJECT_DIR%\target\%APP_ID%"

rem url地址带中文需要urlencode,并且%需要转义，"二进制发布包"URL编码并%转义
set "NEXUS_ORIGINAL_UPLOAD_URL=repository/resources/%APP_ID%/二进制发布包"
set "NEXUS_UPLOAD_URL=repository/resources/%APP_ID%/%%%%E4%%%%BA%%%%8C%%%%E8%%%%BF%%%%9B%%%%E5%%%%88%%%%B6%%%%E5%%%%8F%%%%91%%%%E5%%%%B8%%%%83%%%%E5%%%%8C%%%%85"

rem 打包文件格式(支持zip、tar、tar.gz、dir等),默认设置为zip
set "ASSEMBLY_FORMAT=zip"

rem 设置构建工具为maven
set "BUILD_TOOL=maven"

rem 是否命令行模式调用
set "CMD_MODE=0"

rem 设置部署类型，dev-开发;test-测试;prod-生产
set "DEPLOY_TYPE=prod"

rem snapshots包强制更新,默认为空表示不强制更新快照包
set "MAVEN_SNAPSHOTS="

rem 离线执行命令,默认为空表示不采用离线执行命令
set "MAVEN_OFFLINE="

rem 是否清理构建:1-是,0-否
set "CLEAN_FLAG=1"

rem 函数功能代码
set "FUNCTION_CODE="

rem 子工程名称
set "MODULE_NAME="

rem 根工程的目录
set "ROOT_PROJECT_DIR="

rem 根工程的名称
set "ROOT_PROJECT_NAME="

rem 主工程的目录
set "MAIN_PROJECT_DIR="

rem 是否启用资源目录过滤:1-是,0-否
set "RESOURCE_FILTER_FLAG=1"

rem 设置构建的版本号
set "RELEASE_VERSION="

rem 上传部署包到nexus的参数配置
set "NEXUS_URL="
set "NEXUS_USERNAME="
set "NEXUS_PASSWORD="

rem 获取命令行参数
set "ASSEMBLY_FORMAT_INDEX=-1"
set "BUILD_TOOL_INDEX=-1"
set "CLEAN_FLAG_INDEX=-1"
set "DEPLOY_TYPE_INDEX=-1"
set "FUNCTION_CODE_INDEX=-1"
set "MAIN_PROJECT_DIR_INDEX=-1"
set "MODULE_NAME_INDEX=-1"
set "NEXUS_URL_INDEX=-1"
set "MAVEN_OFFLINE_INDEX=-1"
set "NEXUS_PASSWORD_INDEX=-1"
set "RESOURCE_FILTER_FLAG_INDEX=-1"
set "MAVEN_SNAPSHOTS_INDEX=-1"
set "NEXUS_USERNAME_INDEX=-1"
set "RELEASE_VERSION_INDEX=-1"

set i=0
for %%a in (%*) do (
  if "%%a" == "-a" ( set /a ASSEMBLY_FORMAT_INDEX=!i!+1 )
  if "%%a" == "-b" ( set /a BUILD_TOOL_INDEX=!i!+1 )
  if "%%a" == "-c" ( set /a CLEAN_FLAG_INDEX=!i!+1 )
  if "%%a" == "-d" ( set /a DEPLOY_TYPE_INDEX=!i!+1 )
  if "%%a" == "-f" ( set /a FUNCTION_CODE_INDEX=!i!+1 )
  if "%%a" == "-l" ( set /a MAIN_PROJECT_DIR_INDEX=!i!+1 )
  if "%%a" == "-m" ( set /a MODULE_NAME_INDEX=!i!+1 )
  if "%%a" == "-n" ( set /a NEXUS_URL_INDEX=!i!+1 )
  if "%%a" == "-o" ( set /a MAVEN_OFFLINE_INDEX=!i!+1 )
  if "%%a" == "-p" ( set /a NEXUS_PASSWORD_INDEX=!i!+1 )
  if "%%a" == "-r" ( set /a RESOURCE_FILTER_FLAG_INDEX=!i!+1 )
  if "%%a" == "-s" ( set /a MAVEN_SNAPSHOTS_INDEX=!i!+1 )
  if "%%a" == "-u" ( set /a NEXUS_USERNAME_INDEX=!i!+1 )
  if "%%a" == "-v" ( set /a RELEASE_VERSION_INDEX=!i!+1 )
  set /a i+=1
)

set i=0
for %%a in (%*) do (
  if %ASSEMBLY_FORMAT_INDEX% == !i! ( 
    set "ASSEMBLY_FORMAT=%%a"
    set "ASSEMBLY_FORMAT=!ASSEMBLY_FORMAT:"=!"
  )
  if %BUILD_TOOL_INDEX% == !i! ( 
    set "BUILD_TOOL=%%a"
    set "BUILD_TOOL=!BUILD_TOOL:"=!"
  )
  if %CLEAN_FLAG_INDEX% == !i! ( 
    set "CLEAN_FLAG=%%a"
    set "CLEAN_FLAG=!CLEAN_FLAG:"=!"
  )
  if %DEPLOY_TYPE_INDEX% == !i! ( 
    set "DEPLOY_TYPE=%%a"
    set "DEPLOY_TYPE=!DEPLOY_TYPE:"=!"
  )
  if %FUNCTION_CODE_INDEX% == !i! ( 
    set "FUNCTION_CODE=%%a"
    set "FUNCTION_CODE=!FUNCTION_CODE:"=!"
  )
  if %MAIN_PROJECT_DIR_INDEX% == !i! ( 
    set "MAIN_PROJECT_DIR=%%a"
    set "MAIN_PROJECT_DIR=!MAIN_PROJECT_DIR:"=!"
  )
  if %MODULE_NAME_INDEX% == !i! ( 
    set "MODULE_NAME=%%a"
    set "MODULE_NAME=!MODULE_NAME:"=!"
  )
  if %NEXUS_URL_INDEX% == !i! ( 
    set "NEXUS_URL=%%a"
    set "NEXUS_URL=!NEXUS_URL:"=!"
  )
  if %MAVEN_OFFLINE_INDEX% == !i! ( 
    set "MAVEN_OFFLINE=%%a"
    set "MAVEN_OFFLINE=!MAVEN_OFFLINE:"=!"
  )
  if %NEXUS_PASSWORD_INDEX% == !i! ( 
    set "NEXUS_PASSWORD=%%a"
    set "NEXUS_PASSWORD=!NEXUS_PASSWORD:"=!"
  )
  if %RESOURCE_FILTER_FLAG_INDEX% == !i! ( 
    set "RESOURCE_FILTER_FLAG=%%a"
    set "RESOURCE_FILTER_FLAG=!RESOURCE_FILTER_FLAG:"=!"
  )
  if %MAVEN_SNAPSHOTS_INDEX% == !i! ( 
    set "MAVEN_SNAPSHOTS=%%a"
    set "MAVEN_SNAPSHOTS=!MAVEN_SNAPSHOTS:"=!"
  )
  if %NEXUS_USERNAME_INDEX% == !i! ( 
    set "NEXUS_USERNAME=%%a"
    set "NEXUS_USERNAME=!NEXUS_USERNAME:"=!"
  )
  if %RELEASE_VERSION_INDEX% == !i! ( 
    set "RELEASE_VERSION=%%a"
    set "RELEASE_VERSION=!RELEASE_VERSION:"=!"
  )
  set /a i+=1
)

if not "%ASSEMBLY_FORMAT%"=="tar" (
  if not "%ASSEMBLY_FORMAT%"=="tar.gz" (
    if not "%ASSEMBLY_FORMAT%"=="dir" (
      set "ASSEMBLY_FORMAT=zip"
    )
  )
)
if not "%BUILD_TOOL%"=="gradle" (
  set "BUILD_TOOL=maven"
)
if not "%DEPLOY_TYPE%"=="dev" (
  if not "%DEPLOY_TYPE%"=="test" (
    set "DEPLOY_TYPE=prod"
  )
)
if "%MAVEN_SNAPSHOTS%"=="1" (
  set "MAVEN_SNAPSHOTS=-U"
) else (
  set "MAVEN_SNAPSHOTS="
)
if "%MAVEN_OFFLINE%"=="1" (
  set "MAVEN_OFFLINE=-o"
) else (
  set "MAVEN_OFFLINE="
)

if not "%CLEAN_FLAG%"=="0" (
  set "CLEAN_FLAG=1"
)
if not "%RESOURCE_FILTER_FLAG%"=="0" (
  set "RESOURCE_FILTER_FLAG=1"
)
if not "%FUNCTION_CODE%"=="" (
  set "CMD_MODE=1"
)

if "%NEXUS_URL%"=="" (
  set "NEXUS_URL=%DEFAULT_NEXUS_URL%"
)
if "%NEXUS_USERNAME%"=="" (
  set "NEXUS_USERNAME=%DEFAULT_NEXUS_USERNAME%"
)
if "%NEXUS_PASSWORD%"=="" (
  set "NEXUS_PASSWORD=%DEFAULT_NEXUS_PASSWORD%"
)


:init
cls
echo ==============================================================================
echo $                                                                            $
echo $                   基于统一开发平台CSP的业务系统项目构建                    $
echo $                                                                            $
echo $                         YiRong All Right Reserved                          $
echo $                           Copyright 2002 - 现在                            $
echo $                                                                            $
echo $        -----------------------【pom版本号管理】--------------------        $
echo $        $       11.修改pom版本号                                   $        $
echo $                                                                            $
echo $        -----------------------【项目构建打包】---------------------        $
echo $        $       21.清理项目                22.打包                 $        $
echo $        $       23.打包(BootJar)           24.打包(BootJar全分离)  $        $
echo $        $       25.打包(Common Jar)        26.生成Dockerfile       $        $
echo $                                                                            $
echo $        -----------------------【项目发布】-------------------------        $
echo $        $       31.安装到本地仓库          32.部署到Nexus私服      $        $
echo $        $       33.发布部署包到Nexus私服   34.发布父pom到Nexus私服 $        $
echo $        $       35.安装父pom到本地仓库     36.安装并发布父pom到仓库$        $
echo $                                                                            $
echo $        -----------------------【gitlab代码管理】-------------------        $
echo $        $       41.git更新代码             42.git生成标签          $        $
echo $        $       43.git提交pom.xml          44.git代码发布          $        $
echo $                                                                            $
echo $        -----------------------【其他】-----------------------------        $
echo $        $       91.设置构建参数            92.显示构建参数         $        $
echo $        $       93.清理项目中IDE相关文件                           $        $
echo $        $       98.清除(clear)             99.退出(quit/exit)      $        $
echo $        $        0.帮助(help)                                      $        $
echo $                                                                            $
echo ==============================================================================
echo.
rem 初始化主工程路径
call :initMainProjectDir
rem 选择功能，启用了变量延迟机制，需要对变量进行重置
set "n="
if not "%FUNCTION_CODE%"=="" (
  set "n=%FUNCTION_CODE%"
) else (
  set /p "n=【请选择】:" 
)
echo [%APP_ID%] 需要编译的主工程路径[%MAIN_PROJECT_DIR%],输入的功能代码[%n%]
echo [%APP_ID%] 构建工具:%BUILD_TOOL%, 构建文件格式:%ASSEMBLY_FORMAT%
set "nflag=0"
if "%n%"=="11" call :setVersions & set "nflag=1"
if "%n%"=="21" call :cleanProject & set "nflag=1"
if "%n%"=="22" call :packageProject & set "nflag=1"
if "%n%"=="23" call :packageProject "boot" & set "nflag=1"
if "%n%"=="24" call :packageProject "boot-non-exists,boot" & set "nflag=1"
if "%n%"=="25" call :packageProject "flat,boot" & set "nflag=1"
if "%n%"=="26" call :generateDockerfile "boot" & set "nflag=1"
if "%n%"=="31" call :installProject & set "nflag=1"
if "%n%"=="32" call :deployProject & set "nflag=1"
if "%n%"=="33" call :release2Nexus & set "nflag=1"
if "%n%"=="34" call :deployParentProject "deploy" & set "nflag=1"
if "%n%"=="35" call :deployParentProject "install" & set "nflag=1"
if "%n%"=="36" call :deployParentProject "install deploy" & set "nflag=1"
if "%n%"=="41" call :gitPull & set "nflag=1"
if "%n%"=="42" call :gitTag & set "nflag=1"
if "%n%"=="43" call :gitPushPom & set "nflag=1"
if "%n%"=="44" call :gitPublish & set "nflag=1"
if "%n%"=="91" call :setBuildParam & set "nflag=1"
if "%n%"=="92" call :displaySettingParam & set "nflag=1"
if "%n%"=="93" call :cleanIDE & set "nflag=1"
if "%n%"=="98" cls&%0 & set "nflag=1"
if "%n%"=="99" exit /b
if "%n%"=="0" call :help & set "nflag=1"
if "%nflag%"=="0" (
  echo [%APP_ID%] 输入有误，请重新选择&pause&cls&%0
)
goto :eof


:initMainProjectDir
rem 主工程路径为空，则查找父级以-parent结尾的目录，主要适用于微服务
if "%MAIN_PROJECT_DIR%"=="" (
  cd /d "%BUILD_PROJECT_DIR%\.."
  set "PARENT_PROJECT_NAME="
  set /a "PARENT_PROJECT_NUM=0"
  rem 设置父项目工程名称
  for /f "delims=" %%i in ('dir /ad/b "." ^| findstr "..*[-]parent$"') do (
    if exist "%%i\" (
      if exist "%%i\pom.xml" (
        set "PARENT_PROJECT_NAME=%%i"
	set /a "PARENT_PROJECT_NUM+=1"
      )
    )
  )
  if "!PARENT_PROJECT_NUM!"=="1" (
    set "MAIN_PROJECT_DIR=!CD!\!PARENT_PROJECT_NAME!"
    set "APP_ID=!PARENT_PROJECT_NAME:~0,-7!"
    set "ASSEMBLY_OUTPUT_DIRECTORY=%BUILD_PROJECT_DIR%\target\!APP_ID!"
    set "NEXUS_ORIGINAL_UPLOAD_URL=repository/resources/!APP_ID!/二进制发布包"
    set "NEXUS_UPLOAD_URL=repository/resources/!APP_ID!/%%%%E4%%%%BA%%%%8C%%%%E8%%%%BF%%%%9B%%%%E5%%%%88%%%%B6%%%%E5%%%%8F%%%%91%%%%E5%%%%B8%%%%83%%%%E5%%%%8C%%%%85"
  )
)
if "%MAIN_PROJECT_DIR%"=="" (
  set /p "MAIN_PROJECT_DIR=【请输入需要编译的主工程路径】:"
  if "!MAIN_PROJECT_DIR!"=="" (
    echo 主工程路径为空,程序退出
    goto :end
  ) else (
    for /d %%i in ("!MAIN_PROJECT_DIR!") do (
      set "APP_ID=%%~ni"
    )
    set "ASSEMBLY_OUTPUT_DIRECTORY=%BUILD_PROJECT_DIR%\target\!APP_ID!"
    set "NEXUS_ORIGINAL_UPLOAD_URL=repository/resources/!APP_ID!/二进制发布包"
    set "NEXUS_UPLOAD_URL=repository/resources/!APP_ID!/%E4%BA%8C%E8%BF%9B%E5%88%B6%E5%8F%91%E5%B8%83%E5%8C%85"
  )
)
rem 当主工程目录不为空时需要判断pom.xml文件是否存在
if not "%MAIN_PROJECT_DIR%"=="" (
  if not exist "%MAIN_PROJECT_DIR%\" (
    echo doesn't find [pom.xml] in the folder [%MAIN_PROJECT_DIR%]
    goto :end
  )
  if not exist "%MAIN_PROJECT_DIR%\pom.xml" (
    echo doesn't find [pom.xml] in the folder [%MAIN_PROJECT_DIR%]
    goto :end
  )
)
if exist "%MAIN_PROJECT_DIR%\.gitmodules" (
  set "ROOT_PROJECT_DIR=%MAIN_PROJECT_DIR%"
  for /d %%i in (!ROOT_PROJECT_DIR!) do (
    set "ROOT_PROJECT_NAME=%%~ni"
  )
) else (
  if exist "%MAIN_PROJECT_DIR%\..\.gitmodules" (
    cd /d "%MAIN_PROJECT_DIR%\.."
    set "ROOT_PROJECT_DIR=!CD!"
  )
  for /d %%i in (!ROOT_PROJECT_DIR!) do (
    set "ROOT_PROJECT_NAME=%%~ni"
  )
)
goto :eof


rem 检测是否安装了maven
:checkMaven
call java -version >nul 2>nul
if not %errorlevel% ==0 (
  echo jdk未安装，请检查确认.
  goto :end
)
call mvn -version >nul 2>nul
if not %errorlevel% ==0 (
  echo maven未安装，请检查确认.
  goto :end
)
goto :eof


rem 检测是否安装了git
:checkGit
call git version >nul 2>nul
if not %errorlevel% ==0 (
  echo git未安装，请检查确认.
  goto :end
)
goto :eof


rem 检测是否安装了curl
:checkCurl
call "%BUILD_PROJECT_DIR%\curl.exe" --version >nul 2>nul
if not %errorlevel% ==0 (
  echo curl未安装，请检查确认.
  goto :end
)
goto :eof


:setVersions
call :checkMaven
if not "%CMD_MODE%"=="0" (
  if "%RELEASE_VERSION%"=="" (
    echo 构建的版本号RELEASE_VERSION值为空，请通过命令行传参
    goto :end
  )
) else (
  rem 启用了变量延迟机制，需要对变量进行重置
  set "RELEASE_VERSION="
  set /p "RELEASE_VERSION=【请输入新的版本号】:" 
)
if "%RELEASE_VERSION%"=="" (
  echo 构建的版本号RELEASE_VERSION值为空
) else (
  echo [%APP_ID%] begin ---------修改pom版本号---------
  cd /d "%MAIN_PROJECT_DIR%"
  call mvn versions:set -DnewVersion=%RELEASE_VERSION% -DgenerateBackupPoms=true -DprocessAllModules=true -DallowSnapshots=true
  call mvn versions:commit
  cd /d "%BUILD_PROJECT_DIR%"
  echo [%APP_ID%] end   ---------修改pom版本号---------
)
goto :end


:cleanProject
call :checkMaven
echo.
echo [%APP_ID%] begin------------清理项目------------
cd /d "%BUILD_PROJECT_DIR%"
if "%BUILD_TOOL%"=="gradle" (
  echo [%APP_ID%] gradle clean
  call gradle clean
) else (
  echo [%APP_ID%] mvn clean
  call mvn clean
)
cd /d "%MAIN_PROJECT_DIR%"
if "%BUILD_TOOL%"=="gradle" (
  echo [%APP_ID%] gradle clean
  call gradle clean
) else (
  echo [%APP_ID%] mvn clean
  call mvn clean
)
cd /d "%BUILD_PROJECT_DIR%"
echo [%APP_ID%] end  ------------清理项目------------
goto :end


:packageProject
call :checkMaven
echo.
echo [%APP_ID%] begin-------打包部署包-----
echo [%APP_ID%] 打包文件格式:%ASSEMBLY_FORMAT%
if "%DEPLOY_TYPE%"=="dev" (
  echo [%APP_ID%] 部署类型：开发环境%DEPLOY_TYPE%
) else (
  if "%DEPLOY_TYPE%"=="test" (
    echo [%APP_ID%] 部署类型：测试环境%DEPLOY_TYPE%
  ) else (
    echo [%APP_ID%] 部署类型：生产环境%DEPLOY_TYPE%
  )
)
rem 启用了变量延迟机制，需要对变量进行重置
set "PROFILE_IDS=%~1"
set "moduleName="
set "cleanFlag="
set "resourcesFilterFlag="
set "cleanCmd="
if not "%CMD_MODE%"=="0" (
  set "moduleName=%MODULE_NAME%"
  set "cleanFlag=%CLEAN_FLAG%"
  set "resourcesFilterFlag=%RESOURCE_FILTER_FLAG%"
) else (
  rem 可跟随{groupId}:{artifactId}或者所选模块的相对路径(多个之间以逗号分隔), eg: com.yirong.csp:csp-admin
  set /p "moduleName=【请输入子模块(多个之间以逗号分隔),为空表示所有】:"
  set /p "cleanFlag=【清理构建,1-是;0-否,默认不清理】:"
  set /p "resourcesFilterFlag=【是否启用资源目录过滤,1-是;0-否,默认启用】:"
)
if not "%moduleName%"=="" (
  set "moduleName=-pl %moduleName% -am"
)
if "%cleanFlag%"=="1" (
  set "cleanCmd=clean"
)
if not "%resourcesFilterFlag%"=="0" (
  set "resourcesFilterFlag=1"
)
if "%resourcesFilterFlag%"=="1" (
  if not "%CMD_MODE%"=="0" (
    echo 启用资源目录过滤
  )
  if not "%PROFILE_IDS%"=="" (
    set "PROFILE_IDS=%PROFILE_IDS%,resource-filter"
  ) else (
    set "PROFILE_IDS=resource-filter"
  )
)
if not "%PROFILE_IDS%"=="" (
  set "PROFILE_IDS=-P%PROFILE_IDS%"
)
rem 清除构建工程下的target构建目录
if "%cleanFlag%"=="1" (
  if not "%CMD_MODE%"=="0" (
    echo 清理构建目录
  )
  cd /d "%BUILD_PROJECT_DIR%"
  if "%BUILD_TOOL%"=="gradle" (
    echo [%APP_ID%] gradle clean
    call gradle clean
  ) else (
    echo [%APP_ID%] mvn clean
    call mvn clean
  )
)
cd /d "%MAIN_PROJECT_DIR%"
if "%BUILD_TOOL%"=="gradle" (
    echo [%APP_ID%] gradle %cleanCmd% build %MAVEN_SNAPSHOTS% %MAVEN_OFFLINE% -PbuildBoot=true -PversionNo=%RELEASE_VERSION% -PassemblyFormat=%ASSEMBLY_FORMAT% -PdistOutputDir="%ASSEMBLY_OUTPUT_DIRECTORY%"
    call gradle %cleanCmd% build %MAVEN_SNAPSHOTS% %MAVEN_OFFLINE% -PbuildBoot=true -PversionNo=%RELEASE_VERSION% -Pdeploy.type=%DEPLOY_TYPE% -PassemblyFormat=%ASSEMBLY_FORMAT% -PdistOutputDir="%ASSEMBLY_OUTPUT_DIRECTORY%"
) else (
    echo [%APP_ID%] mvn %cleanCmd% package %MAVEN_SNAPSHOTS% %MAVEN_OFFLINE% %PROFILE_IDS% %moduleName% -Ddeploy.type=%DEPLOY_TYPE% -DbuildProjectDir="%BUILD_PROJECT_DIR%" -DassemblyOutputDirectory="%ASSEMBLY_OUTPUT_DIRECTORY%" -DassemblyFormat=%ASSEMBLY_FORMAT%
    call mvn %cleanCmd% package %MAVEN_SNAPSHOTS% %MAVEN_OFFLINE% %PROFILE_IDS% %moduleName% -Ddeploy.type=%DEPLOY_TYPE% -DbuildProjectDir="%BUILD_PROJECT_DIR%" -DassemblyOutputDirectory="%ASSEMBLY_OUTPUT_DIRECTORY%" -DassemblyFormat=%ASSEMBLY_FORMAT%
)
cd /d "%BUILD_PROJECT_DIR%"
echo [%APP_ID%] end  -------打包部署包-----
goto :end


:generateDockerfile
call :checkMaven
echo.
echo [%APP_ID%] begin-------生成Dockerfile-----
rem 启用了变量延迟机制，需要对变量进行重置
set "PROFILE_IDS=%~1"
set "moduleName="
set "cleanFlag="
set "cleanCmd="
if not "%CMD_MODE%"=="0" (
  set "moduleName=%MODULE_NAME%"
  set "cleanFlag=%CLEAN_FLAG%"
) else (
  rem 可跟随{groupId}:{artifactId}或者所选模块的相对路径(多个之间以逗号分隔), eg: com.yirong.csp:csp-admin
  set /p "moduleName=【请输入子模块(多个之间以逗号分隔),为空表示所有】:"
  set /p "cleanFlag=【清理构建,1-是;0-否,默认不清理】:"
)
if not "%moduleName%"=="" (
  set "moduleName=-pl %moduleName% -am"
)
if "%cleanFlag%"=="1" (
  set "cleanCmd=clean"
)
rem 清除构建工程下的target构建目录
if "%cleanFlag%"=="1" (
  if not "%CMD_MODE%"=="0" (
    echo 清理构建目录
  )
  cd /d "%BUILD_PROJECT_DIR%"
  if "%BUILD_TOOL%"=="gradle" (
    echo [%APP_ID%] gradle clean
    call gradle clean
  ) else (
    echo [%APP_ID%] mvn clean
    call mvn clean
  )
)
cd /d "%MAIN_PROJECT_DIR%"
if "%BUILD_TOOL%"=="gradle" (
  echo [%APP_ID%] gradle %cleanCmd% compile -PbuildBoot=true -PversionNo=%RELEASE_VERSION% -PassemblyFormat=%ASSEMBLY_FORMAT% -PdistOutputDir="%ASSEMBLY_OUTPUT_DIRECTORY%"
  call gradle %cleanCmd% compile -PbuildBoot=true -PversionNo=%RELEASE_VERSION% -PassemblyFormat=%ASSEMBLY_FORMAT% -PdistOutputDir="%ASSEMBLY_OUTPUT_DIRECTORY%"
) else (
  echo [%APP_ID%] mvn %cleanCmd% compile -P%PROFILE_IDS% %moduleName% -DbuildProjectDir="%BUILD_PROJECT_DIR%" -DassemblyOutputDirectory="%ASSEMBLY_OUTPUT_DIRECTORY%" -DassemblyFormat=%ASSEMBLY_FORMAT%
  call mvn %cleanCmd% compile -P%PROFILE_IDS% %moduleName% -DbuildProjectDir="%BUILD_PROJECT_DIR%" -DassemblyOutputDirectory="%ASSEMBLY_OUTPUT_DIRECTORY%" -DassemblyFormat=%ASSEMBLY_FORMAT%
)
cd /d "%BUILD_PROJECT_DIR%"
echo [%APP_ID%] end  -------生成Dockerfile-----
goto :end


:installProject
call :checkMaven
echo.
echo [%APP_ID%] begin---------部署到本地仓库---------
cd /d "%MAIN_PROJECT_DIR%"

rem 启用了变量延迟机制，需要对变量进行重置
set "moduleName="
set "cleanFlag="
set "cleanCmd="
if not "%CMD_MODE%"=="0" (
  set "moduleName=%MODULE_NAME%"
  set "cleanFlag=%CLEAN_FLAG%"
) else (
  rem 可跟随{groupId}:{artifactId}或者所选模块的相对路径(多个之间以逗号分隔), eg: com.yirong.csp:csp-admin
  set /p "moduleName=【请输入子模块(多个之间以逗号分隔),为空表示所有】:"
  set /p "cleanFlag=【清理构建,1-是;0-否,默认不清理】:"
)
if not "%moduleName%"=="" (
  set "moduleName=-pl %moduleName% -am"
)
if "%cleanFlag%"=="1" (
  set "cleanCmd=clean"
)
if "%BUILD_TOOL%"=="gradle" (
  echo [%APP_ID%]  gradle %cleanCmd% publishToMavenLocal -PversionNo=%RELEASE_VERSION%
  call gradle %cleanCmd% publishToMavenLocal -PversionNo=%RELEASE_VERSION%
) else (
  echo [%APP_ID%] mvn %cleanCmd% install %moduleName% 
  call mvn %cleanCmd% install %moduleName%
)
cd /d "%BUILD_PROJECT_DIR%"
echo [%APP_ID%] end  ---------部署到本地仓库---------
goto :end


:deployProject
call :checkMaven
echo.
echo [%APP_ID%] begin---------部署到远程仓库---------
cd /d "%MAIN_PROJECT_DIR%"

rem 启用了变量延迟机制，需要对变量进行重置
set "moduleName="
set "cleanFlag="
set "cleanCmd="
if not "%CMD_MODE%"=="0" (
  set "moduleName=%MODULE_NAME%"
  set "cleanFlag=%CLEAN_FLAG%"
) else (
  rem 可跟随{groupId}:{artifactId}或者所选模块的相对路径(多个之间以逗号分隔), eg: com.yirong.csp:csp-admin
  set /p "moduleName=【请输入子模块(多个之间以逗号分隔),为空表示所有】:"
  set /p "cleanFlag=【清理构建,1-是;0-否,默认不清理】:"
)
if not "%moduleName%"=="" (
  set "moduleName=-pl %moduleName% -am"
)
if "%cleanFlag%"=="1" (
  set "cleanCmd=clean"
)
if "%BUILD_TOOL%"=="gradle" (
  echo [%APP_ID%]  gradle %cleanCmd% publishMavenPublicationToMavenRepository -PversionNo=%RELEASE_VERSION% -Pnexus.url=%NEXUS_URL% -Pnexus.userName=%NEXUS_USERNAME% -Pnexus.password=%NEXUS_PASSWORD%
  call gradle %cleanCmd% publishMavenPublicationToMavenRepository -PversionNo=%RELEASE_VERSION% -Pnexus.url=%NEXUS_URL% -Pnexus.userName=%NEXUS_USERNAME% -Pnexus.password=%NEXUS_PASSWORD%
) else (
  echo [%APP_ID%] mvn %cleanCmd% deploy %moduleName%
  call mvn %cleanCmd% deploy %moduleName%
)
cd /d "%BUILD_PROJECT_DIR%"
echo [%APP_ID%] end  ---------部署到远程仓库---------
goto :end


:deployParentProject
call :checkMaven
echo.
rem 启用了变量延迟机制，需要对变量进行重置
set "TASK_NAME=%~1"
set "cleanFlag="
set "cleanCmd="
if not "%CMD_MODE%"=="0" (
  set "cleanFlag=%CLEAN_FLAG%"
) else (
  set /p "cleanFlag=【是否clean,1-是;0-否】:"
  set /p "RELEASE_VERSION=【请输入新的版本号】:"
)
if "%RELEASE_VERSION%"=="" (
  echo 构建的版本号RELEASE_VERSION值为空
  goto :end
)
cd /d "%MAIN_PROJECT_DIR%"
echo [%APP_ID%] begin ---------修改pom版本号---------
call mvn versions:set -DnewVersion=%RELEASE_VERSION% -DgenerateBackupPoms=true -DprocessAllModules=true -DallowSnapshots=true
echo [%APP_ID%] end   ---------修改pom版本号---------
echo.
echo [%APP_ID%] begin---------部署到仓库---------
if "%cleanFlag%"=="1" (
  set "cleanCmd=clean"
)
if "%BUILD_TOOL%"=="gradle" (
  echo [%APP_ID%] 待补充
) else (
  echo [%APP_ID%] mvn %cleanCmd% %TASK_NAME% -N
  call mvn %cleanCmd% %TASK_NAME% -N
)
echo [%APP_ID%] end  ---------部署到仓库---------
echo [%APP_ID%] begin ---------回滚pom版本号---------
call mvn versions:revert
echo [%APP_ID%] end   ---------回滚pom版本号---------
cd /d "%BUILD_PROJECT_DIR%"
goto :end


:release2Nexus
call :checkCurl
echo.
echo [%APP_ID%] begin-----发布部署包到Nexus私服-----
set "moduleName="
if not "%CMD_MODE%"=="0" (
  set "moduleName=%MODULE_NAME%"
) else (
  rem 启用了变量延迟机制，需要对变量进行重置
  set "RELEASE_VERSION="
  set /p "RELEASE_VERSION=【请输入发布的版本号】:"
  set /p "moduleName=【请输入发布的模块名(多个之间以逗号分隔)，为空表示所有】:"
  rem set /p "NEXUS_URL=【请输入发布的nexus地址,为空默认为%DEFAULT_NEXUS_URL%】:"
  rem set /p "NEXUS_USERNAME=【请输入发布的nexus用户名,为空默认为%DEFAULT_NEXUS_USERNAME%】:"
  rem set /p "NEXUS_PASSWORD=【请输入发布的nexus用户密码,为空默认为%DEFAULT_NEXUS_PASSWORD%】:"
)
if "%RELEASE_VERSION%"=="" (
  echo 发布的版本号RELEASE_VERSION值为空
  goto :end
)
if "%NEXUS_URL%"=="" (
  set "NEXUS_URL=%DEFAULT_NEXUS_URL%"
)
if "%NEXUS_USERNAME%"=="" (
  set "NEXUS_USERNAME=%DEFAULT_NEXUS_USERNAME%"
)
if "%NEXUS_PASSWORD%"=="" (
  set "NEXUS_PASSWORD=%DEFAULT_NEXUS_PASSWORD%"
)
if not exist "%ASSEMBLY_OUTPUT_DIRECTORY%\" (
  echo 目录%ASSEMBLY_OUTPUT_DIRECTORY%不存在
  goto :end
)
if not exist "%ASSEMBLY_OUTPUT_DIRECTORY%\%ASSEMBLY_FORMAT%\%RELEASE_VERSION%\" (
  echo 目录%ASSEMBLY_OUTPUT_DIRECTORY%\%ASSEMBLY_FORMAT%\%RELEASE_VERSION%不存在
  goto :end
)
cd /d "%ASSEMBLY_OUTPUT_DIRECTORY%\%ASSEMBLY_FORMAT%\%RELEASE_VERSION%"
if not "!moduleName!"=="" (
  for %%a in (!moduleName!) do (
    for %%i in (%%a-%RELEASE_VERSION%.%ASSEMBLY_FORMAT%) do (
      echo [%APP_ID%] "%BUILD_PROJECT_DIR%\curl.exe" -v -u %NEXUS_USERNAME%:%NEXUS_PASSWORD% --upload-file %%~nxi %NEXUS_URL%/%NEXUS_ORIGINAL_UPLOAD_URL%/%RELEASE_VERSION%/%%~nxi
      call "%BUILD_PROJECT_DIR%\curl.exe" -v -u %NEXUS_USERNAME%:%NEXUS_PASSWORD% --upload-file %%~nxi %NEXUS_URL%/%NEXUS_UPLOAD_URL%/%RELEASE_VERSION%/%%~nxi
    )
  )
) else (
  for %%i in (?*-%RELEASE_VERSION%.%ASSEMBLY_FORMAT%) do (
    echo [%APP_ID%] "%BUILD_PROJECT_DIR%\curl.exe" -v -u %NEXUS_USERNAME%:%NEXUS_PASSWORD% --upload-file %%~nxi %NEXUS_URL%/%NEXUS_ORIGINAL_UPLOAD_URL%/%RELEASE_VERSION%/%%~nxi
    call "%BUILD_PROJECT_DIR%\curl.exe" -v -u %NEXUS_USERNAME%:%NEXUS_PASSWORD% --upload-file %%~nxi %NEXUS_URL%/%NEXUS_UPLOAD_URL%/%RELEASE_VERSION%/%%~nxi
  )
)
cd /d "%BUILD_PROJECT_DIR%"
echo [%APP_ID%] end  -----发布部署包到Nexus私服-----
goto :end


:gitPull
call :checkGit
echo.
echo [%APP_ID%] begin-----git更新代码-----
if "%ROOT_PROJECT_DIR%"=="" (
  cd /d "%MAIN_PROJECT_DIR%"
  call git pull
  cd /d "%BUILD_PROJECT_DIR%"
) else (
  cd /d "%ROOT_PROJECT_DIR%"
  call git submodule update --remote --merge
  call git pull
  cd /d "%BUILD_PROJECT_DIR%"
)
echo [%APP_ID%] end-----git更新代码-----
goto :end


:gitTag
call :checkGit
if "%ROOT_PROJECT_DIR%"=="" (
  cd /d "%MAIN_PROJECT_DIR%"
) else (
  cd /d "%ROOT_PROJECT_DIR%"
)
if "%CMD_MODE%"=="0" (
  set /p "RELEASE_VERSION=【请输入打标签的版本号】:"
)
if "%RELEASE_VERSION%"=="" (
  echo 提交的版本号RELEASE_VERSION值为空
  goto :end
)
echo.
echo [%APP_ID%] begin-----git生成标签-----
call git tag %RELEASE_VERSION% -m "发布版本%RELEASE_VERSION%"
call git push origin %RELEASE_VERSION%
cd /d "%BUILD_PROJECT_DIR%"
echo [%APP_ID%] end  -----git生成标签-----
goto :end


:gitPushPom
call :checkGit
if "%ROOT_PROJECT_DIR%"=="" (
  echo 未找到submodule，请手工提交代码！
  goto :end
)
set "POM_FILE=pom.xml"
set "RESULT_SUBMODULE_NAMES="
echo.
echo [%APP_ID%] begin-----git提交工程中的%POM_FILE%-----
cd /d "%ROOT_PROJECT_DIR%"
rem 启用了变量延迟机制，需要对变量进行重置
set "PROJECT_UPDATE=0"
set "submoduleNames="
if not "%CMD_MODE%"=="0" (
  set "submoduleNames=%MODULE_NAME%"
) else (
  set /p "submoduleNames=【请输入子工程名称(多个之间以逗号分隔)，为空表示所有】:"
  set /p "RELEASE_VERSION=【请输入提交的版本号】:"
)
if "%RELEASE_VERSION%"=="" (
  echo 提交的版本号RELEASE_VERSION值为空
  goto :end
)
if "%submoduleNames%"=="" (
  cd /d "%ROOT_PROJECT_DIR%\.git\modules"
  for /f "delims=" %%i in ('dir /b') do (
    set "submoduleNames=!submoduleNames!,%%i"
  )
  if not "!submoduleNames!"=="" (
    set "submoduleNames=!submoduleNames:~1!"
  )
)
rem 提交子工程
for %%a in (%submoduleNames%) do (
  if not exist "%ROOT_PROJECT_DIR%\.git\modules\%%a\" (
    echo 子工程[%%a]不存在
  ) else (
    cd /d "%ROOT_PROJECT_DIR%\.git\modules\%%a"
    if exist "config" (
      for /f "tokens=3" %%t in ('type config ^| find "worktree ="') do (
        set "SUBMODULE_PATH=%%t"
	set "SUBMODULE_PATH=!SUBMODULE_PATH:/=\!"
      )
      for /f "tokens=3" %%t in ('type config ^| find "remote ="') do (
        set "SUBMODULE_REMOTE=%%t"
      )
      for /f "tokens=3" %%t in ('type config ^| find "merge ="') do (
        set "SUBMODULE_BRANCH=%%t"
      )
      set "GITBRANCH=1"
      if "!SUBMODULE_REMOTE!"=="" (
        set "GITBRANCH=0"
      )
      if "!SUBMODULE_BRANCH!"=="" (
        set "GITBRANCH=0"
      )
      if not "!GITBRANCH!"=="1" (
        echo 未能获取到子工程[%%a]的代码分支，请确认!
      ) else (
        if not "!SUBMODULE_PATH!"=="" (
	  if exist "%ROOT_PROJECT_DIR%\.git\modules\%%a\!SUBMODULE_PATH!\" (
	    cd /d "%ROOT_PROJECT_DIR%\.git\modules\%%a\!SUBMODULE_PATH!"
	    set "SUBMODULE_FULL_PATH=%ROOT_PROJECT_DIR%\.git\modules\%%a\!SUBMODULE_PATH!"
	    echo.
	    echo -------------------------------------------------------------------------------------------------
	    echo 提交子工程[%%a]中所有的%POM_FILE%,代码分支!SUBMODULE_BRANCH!,子工程路径:!CD!
	    echo -------------------------------------------------------------------------------------------------
	    call git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree fetch origin
	    set "RESULT_FLAG=0"
	    for /f "tokens=2 delims= " %%t in ('git status ^| find "%POM_FILE%"') do (
	      echo %%t | findstr /c:"target/" >nul 2>nul || ( call git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks add -f -- %%t && set "RESULT_FLAG=1" )
	    )
	    if "!RESULT_FLAG!"=="0" (
	      echo 未检测到%POM_FILE%发生修改
	    ) else (
	      call git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks commit -m "构建工具-版本号升级为%RELEASE_VERSION%"
	      call git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks push -v !SUBMODULE_REMOTE! !SUBMODULE_BRANCH:refs/heads/=!
	      call git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree fetch origin
        set "RESULT_SUBMODULE_NAMES=!RESULT_SUBMODULE_NAMES!,%%a"
	    )
	    echo.
	  )
	)
      )
    )
  )
)
rem 更新主工程，并提交主工程下的submodule
if not "!RESULT_SUBMODULE_NAMES!"=="" (
  set "RESULT_SUBMODULE_NAMES=!RESULT_SUBMODULE_NAMES:~1!"
  cd /d "%ROOT_PROJECT_DIR%\.git"
  if exist "config" (
    for /f "tokens=3" %%t in ('type config ^| find "worktree ="') do (
      set "MODULE_PATH=%%t"
      set "MODULE_PATH=!MODULE_PATH:/=\!"
    )
    for /f "tokens=3" %%t in ('type config ^| find "remote ="') do (
      set "MODULE_REMOTE=%%t"
    )
    for /f "tokens=3" %%t in ('type config ^| find "merge ="') do (
      set "MODULE_BRANCH=%%t"
    )
    set "GITBRANCH=1"
    if "!MODULE_REMOTE!"=="" (
      set "GITBRANCH=0"
    )
    if "!MODULE_BRANCH!"=="" (
      set "GITBRANCH=0"
    )
    if "%GITBRANCH%"=="0" (
      echo 未能获取到根工程[%ROOT_PROJECT_NAME%]的代码分支，请确认!
    ) else (
      cd /d "%ROOT_PROJECT_DIR%"
      echo.
      echo -------------------------------------------------------------------------------------------------
      echo 提交根工程[%ROOT_PROJECT_NAME%]中所有的%POM_FILE%,代码分支!MODULE_BRANCH!,子工程路径:!CD!
      echo -------------------------------------------------------------------------------------------------
      echo.
      call git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree fetch origin
      for %%a in (!RESULT_SUBMODULE_NAMES!) do (
        call git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks add %%a/
      )
      call git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks commit -m "构建工具-版本升级%RELEASE_VERSION%"
      call git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks push -v !MODULE_REMOTE! !MODULE_BRANCH:refs/heads/=!
      call git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree fetch origin
    )
  )
)
cd /d "%BUILD_PROJECT_DIR%"
echo [%APP_ID%] end  -----git提交工程中的%POM_FILE%-----
goto :end


:gitPublish
call :checkGit
if "%ROOT_PROJECT_DIR%"=="" (
  echo 未找到submodule，请手工发布代码！
  goto :end
)
if not "%CMD_MODE%"=="0" (
  if "%RELEASE_VERSION%"=="" (
    echo 发布的版本号RELEASE_VERSION值为空，请通过命令行传参
    goto :end
  )
) else (
  rem 启用了变量延迟机制，需要对变量进行重置
  set "RELEASE_VERSION="
  set /p "RELEASE_VERSION=【请输入发布的版本号】:" 
)
if "%RELEASE_VERSION%"=="" (
  echo 发布的版本号RELEASE_VERSION值为空
) else (  
  echo [%APP_ID%] begin   ---------git代码发布,版本号:%RELEASE_VERSION%---------
  set "TEMP_CMD_MODE=%CMD_MODE%"
  rem 设置为其他模式，防止以下函数中调用end函数非命令行模式循环调用init方法或者退出
  set "CMD_MODE=2"
  rem 更新代码、修改版本号、提交版本号文件、打标签(非快照版)
  call :gitPull
  call :setVersions
  call :gitPushPom
  echo %RELEASE_VERSION% | findstr /c:"-SNAPSHOT" >nul 2>nul || ( call :gitTag )
  set "CMD_MODE=!TEMP_CMD_MODE!"
  echo [%APP_ID%] end   ---------git代码发布,版本号:%RELEASE_VERSION%---------
)
goto :end


:setBuildParam
rem 启用了变量延迟机制，需要对变量进行重置
set "RELEASE_VERSION="
set "DEPLOY_TYPE_FLAG=0"
set /p "DEPLOY_TYPE=【设置部署类型，dev-开发;test-测试;prod-生产】:"
set /p "BUILD_TOOL=【设置构建工具，支持maven、gradle】:"
set /p "RELEASE_VERSION=【设置构建版本号】:"
set /p "ASSEMBLY_FORMAT=【设置打包文件格式,支持zip、tar、tar.gz、dir】:"
set /p "NEXUS_URL=【设置Nexus地址】:"
set /p "NEXUS_USERNAME=【设置Nexus用户名】:"
set /p "NEXUS_PASSWORD=【设置Nexus用户密码】:"
set /p "MAVEN_SNAPSHOTS=【强制去远程参考更新snapshot包,1-是;0-否】:"
set /p "MAVEN_OFFLINE=【离线执行命令,即不去远程仓库更新包,1-是;0-否】:"
if "%DEPLOY_TYPE%"=="" (
  set "DEPLOY_TYPE=prod"
)
if "%DEPLOY_TYPE%"=="dev" (
  set "DEPLOY_TYPE_FLAG=1"
)
if "%DEPLOY_TYPE%"=="test" (
  set "DEPLOY_TYPE_FLAG=1"
)
if "%DEPLOY_TYPE%"=="prod" (
  set "DEPLOY_TYPE_FLAG=1"
)
if not "%DEPLOY_TYPE_FLAG%"=="1" (
  echo 部署类型参数设置有误，设置为默认值prod
  set "DEPLOY_TYPE=prod"
)
if not "%BUILD_TOOL%"=="gradle" (
  set "BUILD_TOOL=maven"
)
if not "%ASSEMBLY_FORMAT%"=="tar" (
  if not "%ASSEMBLY_FORMAT%"=="tar.gz" (
    if not "%ASSEMBLY_FORMAT%"=="dir" (
      set "ASSEMBLY_FORMAT=zip"
    )
  )
)
if "%NEXUS_URL%"=="" (
  set "NEXUS_URL=%DEFAULT_NEXUS_URL%"
)
if "%NEXUS_USERNAME%"=="" (
  set "NEXUS_USERNAME=%DEFAULT_NEXUS_USERNAME%"
)
if "%NEXUS_PASSWORD%"=="" (
  set "NEXUS_PASSWORD=%DEFAULT_NEXUS_PASSWORD%"
)
if "%MAVEN_SNAPSHOTS%"=="1" (
  set "MAVEN_SNAPSHOTS=-U"
) else (
  set "MAVEN_SNAPSHOTS="
)
if "%MAVEN_OFFLINE%"=="1" (
  set "MAVEN_OFFLINE=-o"
) else (
  set "MAVEN_OFFLINE="
)
call :displaySettingParam


:displaySettingParam
echo [%APP_ID%] 构建项目工程目录：%BUILD_PROJECT_DIR%
echo [%APP_ID%] 构建输出目录：%ASSEMBLY_OUTPUT_DIRECTORY%
echo [%APP_ID%] 项目根工程目录：%ROOT_PROJECT_DIR%
echo [%APP_ID%] 项目主工程目录：%MAIN_PROJECT_DIR%
if "%DEPLOY_TYPE%"=="dev" (
  echo [%APP_ID%] 部署类型：开发环境%DEPLOY_TYPE%
) else (
  if "%DEPLOY_TYPE%"=="test" (
    echo [%APP_ID%] 部署类型：测试环境%DEPLOY_TYPE%
  ) else (
    echo [%APP_ID%] 部署类型：生产环境%DEPLOY_TYPE%
  )
)
echo [%APP_ID%] 构建工具：%BUILD_TOOL%
echo [%APP_ID%] 打包文件格式：%ASSEMBLY_FORMAT%
echo [%APP_ID%] 发布版本号：%RELEASE_VERSION%
if "%MAVEN_SNAPSHOTS%"=="-U" (
  echo [%APP_ID%] 强制去远程参考更新snapshot包：是
) else (
  echo [%APP_ID%] 强制去远程参考更新snapshot包：否
)
if "%MAVEN_OFFLINE%"=="-o" (
  echo [%APP_ID%] 离线执行命令,即不去远程仓库更新包：是
) else (
  echo [%APP_ID%] 离线执行命令,即不去远程仓库更新包：否
)
echo [%APP_ID%] 发布的Nexus地址：%NEXUS_URL%/%NEXUS_ORIGINAL_UPLOAD_URL%/%RELEASE_VERSION%
echo [%APP_ID%] 发布的Nexus用户名：%NEXUS_USERNAME%
goto :end


:cleanIDE
call :checkMaven
echo.
echo [%APP_ID%] begin------------清理IDE相关文件------------
cd /d "%BUILD_PROJECT_DIR%"
if "%BUILD_TOOL%"=="gradle" (
  echo [%APP_ID%] 暂未实现此功能
) else (
  echo [%APP_ID%] call mvn org.apache.maven.plugins:maven-idea-plugin:clean
  call mvn org.apache.maven.plugins:maven-idea-plugin:clean
  echo [%APP_ID%] call mvn org.apache.maven.plugins:maven-eclipse-plugin:clean
  call mvn org.apache.maven.plugins:maven-eclipse-plugin:clean
)
cd /d "%MAIN_PROJECT_DIR%"
if "%BUILD_TOOL%"=="gradle" (
  echo [%APP_ID%] 暂未实现此功能
) else (
  echo [%APP_ID%] call mvn org.apache.maven.plugins:maven-idea-plugin:clean
  call mvn org.apache.maven.plugins:maven-idea-plugin:clean
  echo [%APP_ID%] call mvn org.apache.maven.plugins:maven-eclipse-plugin:clean
  call mvn org.apache.maven.plugins:maven-eclipse-plugin:clean
)
cd /d "%BUILD_PROJECT_DIR%"
echo [%APP_ID%] end  ------------清理IDE相关文件------------
goto :end


:help
echo.
echo -------------------------------------------------【功能参数说明】-------------------------------------------------
echo $  -f:功能代码                                                        -l:主工程路径                              $
echo $                                                                                                                $
echo $  -v:构建版本号                                                                                                 $
echo $                                                                                                                $
echo $  -m:模块名称(例如: com.yirong.csp:csp-admin)                                                                   $
echo $  -c:清理构建(1-是,0-否，默认1)                                      -r:启用资源目录过滤(1-是,0-否，默认1)      $
echo $  -a:打包文件格式(支持zip、tar、tar.gz、dir，默认zip)                -b:构建工具(支持maven、gradle，默认maven)  $
echo $  -d:部署类型(dev-开发;test-测试;prod-生产，默认prod)                                                           $
echo $  -o:离线执行命令(1-是,0-否，默认0)                                  -s:snapshots包强制更新(1-是,0-否，默认0)   $
echo $                                                                                                                $
echo $  -n:nexus访问地址(默认: %DEFAULT_NEXUS_URL%)                -u:nexus用户名(默认: %DEFAULT_NEXUS_USERNAME%)        $
echo $  -p:nexus用户密码(默认: %DEFAULT_NEXUS_PASSWORD%)                                                                           $
echo $                                                                                                                $
echo -------------------------------------------------【功能命令行调用】-----------------------------------------------
echo 11.修改pom版本号          : call "%SCRIPT_FILE_NAME%" -f "11" -l "主工程路径" -v "修改版本号"
echo 21.清理项目               : call "%SCRIPT_FILE_NAME%" -f "21" -l "主工程路径"
echo 22.打包                   : call "%SCRIPT_FILE_NAME%" -f "22" -l "主工程路径" -m "模块组件名" -c "清理构建" -r "资源目录过滤"
echo 23.打包(BootJar)          : call "%SCRIPT_FILE_NAME%" -f "23" -l "主工程路径" -m "模块组件名" -c "清理构建" -r "资源目录过滤"
echo 24.打包(BootJar全分离)    : call "%SCRIPT_FILE_NAME%" -f "24" -l "主工程路径" -m "模块组件名" -c "清理构建" -r "资源目录过滤"
echo 25.打包(Common Jar)       : call "%SCRIPT_FILE_NAME%" -f "25" -l "主工程路径" -m "模块组件名" -c "清理构建" -r "资源目录过滤"
echo 26.生成Dockerfile         : call "%SCRIPT_FILE_NAME%" -f "26" -l "主工程路径" -m "模块组件名" -c "清理构建" -r "资源目录过滤"
echo 31.安装到本地仓库         : call "%SCRIPT_FILE_NAME%" -f "31" -l "主工程路径" -m "模块组件名" -c "清理构建"
echo 32.部署到Nexus私服        : call "%SCRIPT_FILE_NAME%" -f "32" -l "主工程路径" -m "模块组件名" -c "清理构建"
echo 33.发布部署包到Nexus私服  : call "%SCRIPT_FILE_NAME%" -f "33" -l "主工程路径" -m "模块组件名" -v "发布版本号"
echo 34.发布父pom到Nexus私服   : call "%SCRIPT_FILE_NAME%" -f "34" -l "主工程路径" -v "发布版本号" -c "清理构建"
echo 35.安装父pom到本地仓库    : call "%SCRIPT_FILE_NAME%" -f "35" -l "主工程路径" -v "发布版本号" -c "清理构建"
echo 36.安装并发布父pom到仓库  : call "%SCRIPT_FILE_NAME%" -f "36" -l "主工程路径" -v "发布版本号" -c "清理构建"
echo 41.git更新代码            : call "%SCRIPT_FILE_NAME%" -f "41" -l "主工程路径"
echo 42.git生成标签            : call "%SCRIPT_FILE_NAME%" -f "42" -l "主工程路径" -v "发布版本号"
echo 43.git提交pom.xml         : call "%SCRIPT_FILE_NAME%" -f "43" -l "主工程路径" -v "发布版本号"
echo 44.git代码发布            : call "%SCRIPT_FILE_NAME%" -f "44" -l "主工程路径" -v "发布版本号"
echo  0.帮助(help)             : call "%SCRIPT_FILE_NAME%" -f "0"
goto :end


:end
if "%CMD_MODE%"=="0" (
  echo.
  pause
  goto :init
)
if "%CMD_MODE%"=="1" (
  exit
)
goto :eof
