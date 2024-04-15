@echo off

setlocal enabledelayedexpansion

title 基于统一开发平台CSP的业务系统部署工具

rem 设置项目的部署工程路径
cd /d "%~dp0\.."
set "DEPLOY_PROJECT_DIR=%CD%"

rem 定义变量:脚本文件名称、当前时间、配置文件目录、ini配置文件、lib包的目录变量
set "SCRIPT_FILE_NAME=deploy.bat"
set "CURRENT_HOUR=%time:~0,2%"
set "CURRENT_HOUR=%CURRENT_HOUR: =0%"
set "CURRENT_TIME=%date:~0,4%%date:~5,2%%date:~8,2%.%CURRENT_HOUR%%time:~3,2%%"
set "CONF_FOLDER=conf"
set "INI_FILE=config.ini"
set "LIB_FOLDER=lib"
set "LIB_ADD_FOLDER=add"
set "LIB_DEL_FOLDER=del"

rem 定义变量
set "APP_ID="
set "APP_VERSION="
set "ASSEMBLY_FORMAT=zip"
set "APP_SEPARATOR=,"
set "APP_UNZIP_FOLDER="
set "APP_BACKUP_FOLDER="
set "APP_CHOWN_USER_GROUP="
set "APP_DOCKER_REPOSITORY_URL="
set "APP_DOCKER_REPOSITORY_NAMESPACE="
set "APP_DOCKER_REPOSITORY_USERNAME="
set "APP_DOCKER_VERSION_WITH_DATE=1"
set "APP_DOCKER_OVERWRITE_FLAG=0"
set "DOCKERFILE_SCRIPTS_DIRECTORY="
set "DOCKERFILE_CONF_DIRECTORY="
set "APP_OPT_PASSWORD="
set "APP_OPT_PASSWORD_RETRY_TIMES=3"

rem 从ini文件中读取变量
cd /d "%DEPLOY_PROJECT_DIR%\%CONF_FOLDER%"
for /f "delims=" %%i in ('type "%INI_FILE%" ^| find /i "="') do (
  set "CMD_LINE=%%i"
  set "CMD_LINE=!CMD_LINE: =!"
  set !CMD_LINE!
)
cd /d "%DEPLOY_PROJECT_DIR%"

rem 输入应用名称后获取符合条件的应用名称列表结果
set "RESULT_APP_NAMES="

rem 是否命令行模式调用
set "CMD_MODE=0"

rem 应用名称，多个之间请用[,]隔开
set "APP_NAMES="

rem 函数功能代码
set "FUNCTION_CODE="

rem 操作密码
set "OPT_PASSWORD="

rem 密码是否验证通过:1-是,0-否
set "PASSWORD_VALIDATE_FLAG=0"

rem 搜索jar包的关键词
set "SEARCH_JAR_FILE_NAMES="

rem bootstrap.yml替换前的内容、替换后的内容
set "BOOTSTRAP_ORIGINAL_CONTENT="
set "BOOTSTRAP_NEW_CONTENT="

rem 容器镜像仓库地址、命名空间、用户名、密码等信息
set "DOCKER_REPOSITORY_URL="
set "DOCKER_REPOSITORY_NAMESPACE="
set "DOCKER_REPOSITORY_USERNAME="
set "DOCKER_REPOSITORY_PASSWORD="
rem Docker镜像的版本号
set "DOCKER_BUILD_VERSION="

rem 获取命令行参数
set "ASSEMBLY_FORMAT_INDEX=-1"
set "FUNCTION_CODE_INDEX=-1"
set "SEARCH_JAR_FILE_NAMES_INDEX=-1"
set "APP_NAMES_INDEX=-1"
set "BOOTSTRAP_NEW_CONTENT_INDEX=-1"
set "BOOTSTRAP_ORIGINAL_CONTENT_INDEX=-1"
set "OPT_PASSWORD_INDEX=-1"
set "APP_VERSION_INDEX=-1"
set "DOCKER_REPOSITORY_URL_INDEX=-1"
set "DOCKER_REPOSITORY_NAMESPACE_INDEX=-1"
set "DOCKER_REPOSITORY_USERNAME_INDEX=-1"
set "DOCKER_REPOSITORY_PASSWORD_INDEX=-1"
set "DOCKER_BUILD_VERSION_INDEX=-1"

set i=0
for %%a in (%*) do (
  if "%%a" == "-a" ( set /a ASSEMBLY_FORMAT_INDEX=!i!+1 )
  if "%%a" == "-f" ( set /a FUNCTION_CODE_INDEX=!i!+1 )
  if "%%a" == "-k" ( set /a SEARCH_JAR_FILE_NAMES_INDEX=!i!+1 )
  if "%%a" == "-m" ( set /a APP_NAMES_INDEX=!i!+1 )
  if "%%a" == "-n" ( set /a BOOTSTRAP_NEW_CONTENT_INDEX=!i!+1 )
  if "%%a" == "-o" ( set /a BOOTSTRAP_ORIGINAL_CONTENT_INDEX=!i!+1 )
  if "%%a" == "-p" ( set /a OPT_PASSWORD_INDEX=!i!+1 )
  if "%%a" == "-v" ( set /a APP_VERSION_INDEX=!i!+1 )
  if "%%a" == "-R" ( set /a DOCKER_REPOSITORY_URL_INDEX=!i!+1 )
  if "%%a" == "-N" ( set /a DOCKER_REPOSITORY_NAMESPACE_INDEX=!i!+1 )
  if "%%a" == "-U" ( set /a DOCKER_REPOSITORY_USERNAME_INDEX=!i!+1 )
  if "%%a" == "-P" ( set /a DOCKER_REPOSITORY_PASSWORD_INDEX=!i!+1 )
  if "%%a" == "-V" ( set /a DOCKER_BUILD_VERSION_INDEX=!i!+1 )
  set /a i+=1
)

set i=0
for %%a in (%*) do (
  if %ASSEMBLY_FORMAT_INDEX% == !i! ( 
    set "ASSEMBLY_FORMAT=%%a"
    set "ASSEMBLY_FORMAT=!ASSEMBLY_FORMAT:"=!"
  )
  if %FUNCTION_CODE_INDEX% == !i! ( 
    set "FUNCTION_CODE=%%a"
    set "FUNCTION_CODE=!FUNCTION_CODE:"=!"
  )
  if %SEARCH_JAR_FILE_NAMES_INDEX% == !i! ( 
    set "SEARCH_JAR_FILE_NAMES=%%a"
    set "SEARCH_JAR_FILE_NAMES=!SEARCH_JAR_FILE_NAMES:"=!"
  )
  if %APP_NAMES_INDEX% == !i! ( 
    set "APP_NAMES=%%a"
    set "APP_NAMES=!APP_NAMES:"=!"
  )
  if %BOOTSTRAP_NEW_CONTENT_INDEX% == !i! ( 
    set "BOOTSTRAP_NEW_CONTENT=%%a"
    set "BOOTSTRAP_NEW_CONTENT=!BOOTSTRAP_NEW_CONTENT:"=!"
  )
  if %BOOTSTRAP_ORIGINAL_CONTENT_INDEX% == !i! ( 
    set "BOOTSTRAP_ORIGINAL_CONTENT=%%a"
    set "BOOTSTRAP_ORIGINAL_CONTENT=!BOOTSTRAP_ORIGINAL_CONTENT:"=!"
  )
  if %OPT_PASSWORD_INDEX% == !i! ( 
    set "OPT_PASSWORD=%%a"
    set "OPT_PASSWORD=!OPT_PASSWORD:"=!"
  )
  if %APP_VERSION_INDEX% == !i! ( 
    set "APP_VERSION=%%a"
    set "APP_VERSION=!APP_VERSION:"=!"
  )
  if %DOCKER_REPOSITORY_URL_INDEX% == !i! ( 
    set "DOCKER_REPOSITORY_URL=%%a"
    set "DOCKER_REPOSITORY_URL=!DOCKER_REPOSITORY_URL:"=!"
  )
  if %DOCKER_REPOSITORY_NAMESPACE_INDEX% == !i! ( 
    set "DOCKER_REPOSITORY_NAMESPACE=%%a"
    set "DOCKER_REPOSITORY_NAMESPACE=!DOCKER_REPOSITORY_NAMESPACE:"=!"
  )
  if %DOCKER_REPOSITORY_USERNAME_INDEX% == !i! ( 
    set "DOCKER_REPOSITORY_USERNAME=%%a"
    set "DOCKER_REPOSITORY_USERNAME=!DOCKER_REPOSITORY_USERNAME:"=!"
  )
  if %DOCKER_REPOSITORY_PASSWORD_INDEX% == !i! ( 
    set "DOCKER_REPOSITORY_PASSWORD=%%a"
    set "DOCKER_REPOSITORY_PASSWORD=!DOCKER_REPOSITORY_PASSWORD:"=!"
  )
  if %DOCKER_BUILD_VERSION_INDEX% == !i! ( 
    set "DOCKER_BUILD_VERSION=%%a"
    set "DOCKER_BUILD_VERSION=!DOCKER_BUILD_VERSION:"=!"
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
if not "%FUNCTION_CODE%"=="" (
  set "CMD_MODE=1"
)


:init
cls
echo ==============================================================================
echo $                                                                            $
echo $                   基于统一开发平台CSP的业务系统部署工具                    $
echo $                                                                            $
echo $                         YiRong All Right Reserved                          $
echo $                          Copyright (C) 2002-现在                           $
echo $                                                                            $
echo $        -----------------------【应用清单】------------------------$        $
echo $        $       11.应用文件列表            12.应用文件夹列表       $        $
echo $        $       13.解压应用                                        $        $
echo $                                                                            $
echo $        -----------------------【应用准备】------------------------$        $
echo $        $       21.应用赋权(仅显示)        22.查找应用中的jar包    $        $
echo $        $       23.复制jar包到应用         24.从应用中删除jar包    $        $
echo $        $       25.修改bootstrap.yml       26.拷贝bootstrap.yml    $        $
echo $                                                                            $
echo $        -----------------------【应用服务操作】--------------------$        $
echo $        $       31.应用服务启动            32.应用服务停止         $        $
echo $                                                                            $
echo $        -----------------------【Docker构建上云】------------------$        $
echo $        $       41.构建Docker镜像          42.推送Docker镜像       $        $
echo $        $       43.登录Docker仓库          44.登出Docker仓库       $        $
echo $                                                                            $
echo $        -----------------------【其他】----------------------------$        $
echo $        $       91.设置构建参数            92.显示构建参数         $        $
echo $        $       98.清除(clear)             99.退出(quit/exit)      $        $
echo $        $        0.帮助(help)                                      $        $
echo $                                                                            $
echo ==============================================================================
rem 选择功能，启用了变量延迟机制，需要对变量进行重置
set "n="
if "%CMD_MODE%"=="0" (
  set /p "n=【请选择】:"
) else (
  set "n=%FUNCTION_CODE%"
)
echo.
echo     当前路径:%DEPLOY_PROJECT_DIR%,输入的功能代码[%n%]
echo 容器镜像仓库:%APP_DOCKER_REPOSITORY_URL%      命名空间:%APP_DOCKER_REPOSITORY_NAMESPACE%
echo   应用版本号:%APP_VERSION%      应用打包文件格式:%ASSEMBLY_FORMAT%      应用分隔符:%APP_SEPARATOR%
echo   应用版本号:%APP_VERSION%
echo   应用版本号:%APP_VERSION%
echo 请确认以上环境变量【容器镜像服务-命名空间】、【应用版本号】是否正确，若不正确可手工修改环境脚本[%CONF_FOLDER%\%INI_FILE%]中的变量。
echo.
set "nflag=0"
if "%n%"=="11" call :listAppFiles & set "nflag=1"
if "%n%"=="12" call :listAppFolders & set "nflag=1"
if "%n%"=="13" call :unzipAppFiles & set "nflag=1"
if "%n%"=="21" call :chmodApp & set "nflag=1"
if "%n%"=="22" call :searchLibJar & set "nflag=1"
if "%n%"=="23" call :copyLibJar & set "nflag=1"
if "%n%"=="24" call :delLibJar & set "nflag=1"
if "%n%"=="25" call :modifyBootStrapYml & set "nflag=1"
if "%n%"=="26" call :copyBootStrapYml & set "nflag=1"
if "%n%"=="31" call :startApp & set "nflag=1"
if "%n%"=="32" call :stopApp & set "nflag=1"
if "%n%"=="41" call :buildAppDocker & set "nflag=1"
if "%n%"=="42" call :pushAppDocker & set "nflag=1"
if "%n%"=="43" call :loginAppDocker & set "nflag=1"
if "%n%"=="44" call :logoutAppDocker & set "nflag=1"
if "%n%"=="91" call :setBuildParam & set "nflag=1"
if "%n%"=="92" call :displaySettingParam & set "nflag=1"
if "%n%"=="98" cls&%0 & set "nflag=1"
if "%n%"=="99" exit /b
if "%n%"=="0" call :help & set "nflag=1"
if "%nflag%"=="0" (
  echo [%APP_ID%] 输入有误，请重新选择&pause&cls&%0
)
goto :eof


rem 检测是否安装了maven
:checkJdk
call java -version >nul 2>nul
if not %errorlevel% ==0 (
  echo jdk未安装，请检查确认.
  goto :end
)
goto :eof


rem 检测是否安装了Docker
:checkDocker
call docker --version >nul 2>nul
if not %errorlevel% ==0 (
  echo Docker未安装，请检查确认.
  goto :end
)
call docker ps -a >nul 2>nul
if not %errorlevel% ==0 (
  echo Docker未启动，请检查确认.
  goto :end
)
goto :eof


rem 获取应用文件名称列表
:getAppFiles
set "RESULT_APP_NAMES="
set "INPUT_APP_NAMES=%~1"
if "%INPUT_APP_NAMES%"=="" (
  set "INPUT_APP_NAMES=all"
)
cd /d "%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%"
if "%INPUT_APP_NAMES%"=="all" (
	if "%ASSEMBLY_FORMAT%"=="dir" (
		for /f "delims=" %%i in ('dir /ad/b "." ^| findstr /R "..*[-]%APP_VERSION%$"') do (
			set "RESULT_APP_NAMES=!RESULT_APP_NAMES!%APP_SEPARATOR%%%i"
		)
	) else (
		for /f "delims=" %%i in ('dir /a-d/b "." ^| findstr /R "..*[-]%APP_VERSION%\.%ASSEMBLY_FORMAT%$"') do (
			set "RESULT_APP_NAMES=!RESULT_APP_NAMES!%APP_SEPARATOR%%%i"
		)
	)
) else (
  for %%j in (%INPUT_APP_NAMES%) do (
    set "var=%%j"
		if "%ASSEMBLY_FORMAT%"=="dir" (
      for /f "delims=" %%i in ('dir /ad/b "." ^| findstr /R "^^!var![-]%APP_VERSION%$"') do (
				set "RESULT_APP_NAMES=!RESULT_APP_NAMES!%APP_SEPARATOR%%%i"
			)
		) else (
      for /f "delims=" %%i in ('dir /a-d/b "." ^| findstr /R "^^!var![-]%APP_VERSION%\.%ASSEMBLY_FORMAT%$"') do (
				set "RESULT_APP_NAMES=!RESULT_APP_NAMES!%APP_SEPARATOR%%%i"
			)
		)
	)
)
cd /d "%DEPLOY_PROJECT_DIR%"
if not "%RESULT_APP_NAMES%"=="" (
  set "RESULT_APP_NAMES=%RESULT_APP_NAMES:~1%"
)
goto :eof


rem 获取应用文件夹名称列表
:getAppFolders
set "RESULT_APP_NAMES="
set "INPUT_APP_NAMES=%~1"
if "%INPUT_APP_NAMES%"=="" (
  set "INPUT_APP_NAMES=all"
)
if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\" (
  if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\" (
		cd /d "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%"
		if "%INPUT_APP_NAMES%"=="all" (
			for /f "delims=" %%i in ('dir /ad/b "." ^| findstr /R "..*[-]%APP_VERSION%$"') do (
				set "RESULT_APP_NAMES=!RESULT_APP_NAMES!%APP_SEPARATOR%%%i"
			)
		) else (
			for %%j in (%INPUT_APP_NAMES%) do (
				set "var=%%j"
        for /f "delims=" %%i in ('dir /ad/b "." ^| findstr /R "^^!var![-]%APP_VERSION%$"') do (
					set "RESULT_APP_NAMES=!RESULT_APP_NAMES!%APP_SEPARATOR%%%i"
				)
			)
		)
		cd /d "%DEPLOY_PROJECT_DIR%"
	)
)
if not "%RESULT_APP_NAMES%"=="" (
  set "RESULT_APP_NAMES=%RESULT_APP_NAMES:~1%"
)
goto :eof


rem 初始化AppNames
:initAppNames
set "CALL_FUN_NAME=%~1"
set "REMIND_INFO=%~2"
if "%CMD_MODE%"=="0" (
  set /p "APP_NAMES=【请输入需要%REMIND_INFO%，多个之间请用[%APP_SEPARATOR%]隔开。为空表示全部】:"
)
call :%CALL_FUN_NAME% "%APP_NAMES%"
if "%RESULT_APP_NAMES%"=="" (
  if "%APP_NAMES%"=="" (
    echo 未能找到应用名称以[-%APP_VERSION%]结尾的部署包。
  ) else (
    echo 未能找到应用名称为[%APP_NAMES%],版本号为[%APP_VERSION%]的部署包。
  )
)
goto :eof


rem 验证操作密码
:validatePassword
set "REMIND_INFO=%~1"
set "PASSWORD_VALIDATE_FLAG=0"
if "%CMD_MODE%"=="0" (
	for /l %%i in (1,1,%APP_OPT_PASSWORD_RETRY_TIMES%) do (
		set /p "OPT_PASSWORD=【%REMIND_INFO%,请输入操作密码,输入q退出本次操作】:"
    if "!OPT_PASSWORD!"=="q" (
      echo 本次操作主动退出！
      goto :end
    )
		if "!OPT_PASSWORD!"=="%APP_OPT_PASSWORD%" (
      set "PASSWORD_VALIDATE_FLAG=1"
			goto :validatePasswordSuccess
		)
    echo 第%%i次输入的密码不正确，请确认。
	)
) else (
	if "%OPT_PASSWORD%"=="%APP_OPT_PASSWORD%" (
		set "PASSWORD_VALIDATE_FLAG=1"
	)
)
if not "%PASSWORD_VALIDATE_FLAG%"=="1" (
  echo 输入的密码不正确，请确认。本次操作退出！
	goto :end
)
goto :eof


:validatePasswordSuccess
echo 操作密码验证成功.
goto :eof


rem 应用文件列表
:listAppFiles
if not exist "%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%\" (
  echo 目录[%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%]不存在
  goto :end
)
call :validatePassword "查看应用文件列表"
if "%ASSEMBLY_FORMAT%"=="dir" (
  echo 目录[%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%]中以[-%APP_VERSION%]结尾的文件夹列表:
) else (
  echo 目录[%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%]中以[-%APP_VERSION%.%ASSEMBLY_FORMAT%]结尾的文件列表:
)
call :getAppFiles ""
if "%RESULT_APP_NAMES%"=="" (
  echo 未能找到符合条件的应用文件列表
) else (
  for %%a in (%RESULT_APP_NAMES%) do (
    echo %%a
  )
)
goto :end


rem 应用文件夹列表
:listAppFolders
if not exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\" (
  echo 目录[%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%]不存在
  goto :end
)
call :validatePassword "查看应用文件夹列表"
echo 目录[%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%]中以[-%APP_VERSION%]结尾的文件夹列表:
call :getAppFolders ""
if "%RESULT_APP_NAMES%"=="" (
  echo 未能找到符合条件的应用文件夹列表
) else (
  for %%a in (%RESULT_APP_NAMES%) do (
    echo %%a
  )
)
goto :end


rem 解压应用
:unzipAppFiles
call :initAppNames "getAppFiles" "解压的应用文件列表"
echo 【待解压的应用文件列表[%RESULT_APP_NAMES%]】
call :validatePassword "解压上述应用"
set "BACKUP_HOUR=%time:~0,2%"
set "BACKUP_HOUR=%BACKUP_HOUR: =0%"
set "BACKUP_TIME=%date:~0,4%%date:~5,2%%date:~8,2%.%BACKUP_HOUR%%time:~3,2%%"
if not exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\" (
  MD "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%"
)
if not exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\" (
  MD "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%"
)
if not exist "%DEPLOY_PROJECT_DIR%\%APP_BACKUP_FOLDER%\" (
  MD "%DEPLOY_PROJECT_DIR%\%APP_BACKUP_FOLDER%"
)
if not exist "%DEPLOY_PROJECT_DIR%\%APP_BACKUP_FOLDER%\%APP_VERSION%\" (
  MD "%DEPLOY_PROJECT_DIR%\%APP_BACKUP_FOLDER%\%APP_VERSION%"
)
cd /d "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%"
set "RESULT_UNZIP_APP_NAMES="
for %%a in (%RESULT_APP_NAMES%) do (
  set "RESULT_APP_NAME=%%a"
  set "APP_FOLDER=!RESULT_APP_NAME:.%ASSEMBLY_FORMAT%=!"
  set "CONTINUE_FLAG=0"
  set "UNZIP_FLAG=0"
  echo.
  echo --------------------应用文件[!RESULT_APP_NAME!]:解压--------------------
  if exist "!APP_FOLDER!" (
    if "%CMD_MODE%"=="0" (
      set /p "CONTINUE_FLAG=【应用[!APP_FOLDER!]已存在，继续则会备份该应用到目录[%DEPLOY_PROJECT_DIR%\%APP_BACKUP_FOLDER%\%APP_VERSION%]下？1-是;其他-否】:"
	  ) else (
      set "CONTINUE_FLAG=1"
    )
	  if "!CONTINUE_FLAG!"=="1" (
	    move "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!APP_FOLDER!" "%DEPLOY_PROJECT_DIR%\%APP_BACKUP_FOLDER%\%APP_VERSION%\!APP_FOLDER!-bak%BACKUP_TIME%"
      echo 备份旧应用[!APP_FOLDER!]到目录[%DEPLOY_PROJECT_DIR%\%APP_BACKUP_FOLDER%\%APP_VERSION%],应用的新名称为[!APP_FOLDER!-bak%BACKUP_TIME%]
      set "UNZIP_FLAG=1"
    ) else (
      echo 跳过应用[!APP_FOLDER!]
	  )
	)else (
    set "UNZIP_FLAG=1"
  )
  if "!UNZIP_FLAG!"=="1" (
    echo 开始解压应用文件[!RESULT_APP_NAME!]
    if "%ASSEMBLY_FORMAT%"=="zip" (
      "%DEPLOY_PROJECT_DIR%\bin\7z.exe" x "%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%\!RESULT_APP_NAME!" -o"%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\" -aoa
    ) else (
      if "%ASSEMBLY_FORMAT%"=="tar" (
        "%DEPLOY_PROJECT_DIR%\bin\7z.exe" x "%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%\!RESULT_APP_NAME!" -o"%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\" -aoa
      ) else (
        if "%ASSEMBLY_FORMAT%"=="tar.gz" (
			    "%DEPLOY_PROJECT_DIR%\bin\7z.exe" x "%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%\!RESULT_APP_NAME!" -o"%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%\" -aoa
			    "%DEPLOY_PROJECT_DIR%\bin\7z.exe" x "%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%\!APP_FOLDER!.tar" -o"%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\" -aoa
			    rem 删除中间过程生成的文件
          if exist "%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%\!APP_FOLDER!.tar" (
            del /f /s /q "%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%\!APP_FOLDER!.tar"
          )
        ) else (
          if "%ASSEMBLY_FORMAT%"=="dir" (
            xcopy "%DEPLOY_PROJECT_DIR%\%ASSEMBLY_FORMAT%\%APP_VERSION%\!RESULT_APP_NAME!\!RESULT_APP_NAME!" "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!RESULT_APP_NAME!\" /s/e/q/y
          ) else (
            echo 应用文件[!RESULT_APP_NAME!]的文件格式为%ASSEMBLY_FORMAT%,暂未实现解压功能
          )
        )
      )
    )
    set "RESULT_UNZIP_APP_NAMES=!RESULT_UNZIP_APP_NAMES!%APP_SEPARATOR%!RESULT_APP_NAME!"
    echo 完成应用文件[!RESULT_APP_NAME!]的解压
  )
)
echo.
if not "%RESULT_UNZIP_APP_NAMES%"=="" (
  set "RESULT_UNZIP_APP_NAMES=%RESULT_UNZIP_APP_NAMES:~1%"
  echo 综述,完成应用文件[!RESULT_UNZIP_APP_NAMES!]的解压
) else (
  echo 综述,没有完成应用[%RESULT_APP_NAMES%]的解压
)
cd /d "%DEPLOY_PROJECT_DIR%"
goto :end

rem 应用赋权
:chmodApp
echo 应用赋权,windows平台无需实现.
goto :end


rem 查找应用中的jar包
:searchLibJar
call :initAppNames "getAppFolders" "查找jar包的应用名称"
echo 【待查找jar包的应用列表[%RESULT_APP_NAMES%]】
call :validatePassword "查找上述应用的jar包"
if "%CMD_MODE%"=="0" (
  set /p "SEARCH_JAR_FILE_NAMES=【请输入查找jar包的关键字】:"
)
cd /d "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%"
set "RESULT_SEARCH_JAR_APP_NAMES="
for %%a in (%RESULT_APP_NAMES%) do (
  set "RESULT_APP_NAME=%%a"
  echo.
  echo --------------------应用[!RESULT_APP_NAME!]:查找jar包--------------------
  set "RESULT_FLAG=0"
  set "JAR_FOLDERS=!RESULT_APP_NAME!\%LIB_FOLDER%,!RESULT_APP_NAME!\WEB-INF\%LIB_FOLDER%"
  for %%b in (!JAR_FOLDERS!) do (
    set "JAR_FOLDER=%%b"
    if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!JAR_FOLDER!\" (
      cd /d "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!JAR_FOLDER!"
      for /f "delims=" %%i in ('dir /a-d/b "." ^| findstr ".*%SEARCH_JAR_FILE_NAMES%.*[.]jar$"') do (
        set "JAR_FILE_NAME=%%i"
        if exist "!JAR_FILE_NAME!" (
          echo !JAR_FILE_NAME!
          set "RESULT_FLAG=1"
        )
      )
    )
  )
  if "!RESULT_FLAG!"=="1" (
    set "RESULT_SEARCH_JAR_APP_NAMES=!RESULT_SEARCH_JAR_APP_NAMES!%APP_SEPARATOR%!RESULT_APP_NAME!"
    echo 完成应用[!RESULT_APP_NAME!]的jar包查找
  ) else (
    echo 没有查找到符合条件的jar包
  )
)
echo.
if not "%RESULT_SEARCH_JAR_APP_NAMES%"=="" (
  set "RESULT_SEARCH_JAR_APP_NAMES=%RESULT_SEARCH_JAR_APP_NAMES:~1%"
  echo 综述,完成应用[!RESULT_SEARCH_JAR_APP_NAMES!]]的jar包查找
) else (
  echo 综述,没有完成应用[%RESULT_APP_NAMES%]的jar包查找
)
cd /d "%DEPLOY_PROJECT_DIR%"
goto :end


rem 复制jar包(如隔离网闸驱动)到应用
:copyLibJar
if not exist "%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\" (
  echo jar包根目录[%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%]不存在.
  goto :end
) 
if not exist "%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\%LIB_ADD_FOLDER%\" (
  echo 待添加同步的jar包目录[%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\%LIB_ADD_FOLDER%]不存在.
  goto :end
) 
cd /d "%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\%LIB_ADD_FOLDER%"
rem 获取需要添加的同步jar包清单
set "RESULT_JAR_FILENAMES="
for /f "delims=" %%i in ('dir /a-d/b "." ^| findstr /R ".*\.jar$"') do (
  set "SEARCH_JAR_FILE=%%i"
  set "RESULT_JAR_FILENAMES=!RESULT_JAR_FILENAMES!%APP_SEPARATOR%!SEARCH_JAR_FILE!"
)
if "%RESULT_JAR_FILENAMES%"=="" (
  echo 目录[%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\%LIB_ADD_FOLDER%]不存在待添加同步的jar包.
  goto :end
)
set "RESULT_JAR_FILENAMES=%RESULT_JAR_FILENAMES:~1%"
call :initAppNames "getAppFolders" "拷贝jar包(如隔离网闸驱动)的应用名称"
echo 【待拷贝jar包的应用列表[%RESULT_APP_NAMES%]
echo 【待拷贝jar包的列表[%RESULT_JAR_FILENAMES%]
call :validatePassword "拷贝jar包到上述应用"
cd /d "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%"
set "RESULT_COPY_APP_NAMES="
for %%a in (%RESULT_APP_NAMES%) do (
  set "RESULT_APP_NAME=%%a"
  echo.
  echo --------------------应用[!RESULT_APP_NAME!]:拷贝jar包--------------------
  set "RESULT_COPY_JAR_FILES="
  set "JAR_FOLDERS=!RESULT_APP_NAME!\%LIB_FOLDER%,!RESULT_APP_NAME!\WEB-INF\%LIB_FOLDER%"
  for %%b in (!JAR_FOLDERS!) do (
    set "JAR_FOLDER=%%b"
    if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!JAR_FOLDER!\" (
      for /f "delims=" %%c in ('dir /a-d/b "%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\%LIB_ADD_FOLDER%" ^| findstr /R ".*\.jar$"') do (
        set "RESULT_JAR_FILENAME=%%c"
        echo 拷贝jar包[!RESULT_JAR_FILENAME!]到应用[!RESULT_APP_NAME!]
        copy /Y "%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\%LIB_ADD_FOLDER%\!RESULT_JAR_FILENAME!" "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!JAR_FOLDER!\"
        set "RESULT_COPY_JAR_FILES=!RESULT_COPY_JAR_FILES!%APP_SEPARATOR%!RESULT_JAR_FILENAME!"
      )
    )
  )
  if not "!RESULT_COPY_JAR_FILES!"=="" (
     set "RESULT_COPY_JAR_FILES=!RESULT_COPY_JAR_FILES:~1!"
     set "RESULT_COPY_APP_NAMES=!RESULT_COPY_APP_NAMES!%APP_SEPARATOR%!RESULT_APP_NAME!"
     echo 完成jar包[!RESULT_COPY_JAR_FILES!]的拷贝.
  ) else (
    echo 目录[!JAR_FOLDERS!]不存在，无需同步添加的jar包
  )
)
echo.
if not "%RESULT_COPY_APP_NAMES%"=="" (
  set "RESULT_COPY_APP_NAMES=%RESULT_COPY_APP_NAMES:~1%"
  echo 综述,完成jar包到应用!RESULT_COPY_APP_NAMES!]的拷贝.
) else (
  echo 综述,没有完成jar包到应用[%RESULT_APP_NAMES%]的拷贝
)
cd /d "%DEPLOY_PROJECT_DIR%"
goto :end


rem 从应用中删除jar包(如隔离网闸驱动)
:delLibJar
if not exist "%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\" (
  echo jar包根目录[%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%]不存在.
  goto :end
)
if not exist "%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\%LIB_DEL_FOLDER%\" (
  echo jar包根目录[%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\%LIB_DEL_FOLDER%]不存在.
  goto :end
)
cd /d "%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\%LIB_DEL_FOLDER%"
rem 获取需要删除的同步jar包清单
set "RESULT_JAR_FILENAMES="
for /f "delims=" %%i in ('dir /a-d/b "." ^| findstr /R ".*\.jar$"') do (
  set "RESULT_JAR_FILENAMES=!RESULT_JAR_FILENAMES!%APP_SEPARATOR%%%i"
)
if "%RESULT_JAR_FILENAMES%"=="" (
  echo 目录[%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\%LIB_DEL_FOLDER%]不存在待删除同步的jar包.
  end
)
set "RESULT_JAR_FILENAMES=%RESULT_JAR_FILENAMES:~1%"
call :initAppNames "getAppFolders" "删除jar包(如隔离网闸驱动)的应用名称"
echo 【待删除jar包的应用列表[%RESULT_APP_NAMES%]
echo 【待删除jar包的列表[%RESULT_JAR_FILENAMES%]
call :validatePassword "从上述应用中删除jar包"
cd /d "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%"
set "RESULT_DEL_APP_NAMES="
for %%a in (%RESULT_APP_NAMES%) do (
  set "RESULT_APP_NAME=%%a"
  echo.
  echo --------------------应用[!RESULT_APP_NAME!]:删除jar包--------------------
  set "RESULT_DEL_JAR_FILES="
  set "JAR_FOLDERS=!RESULT_APP_NAME!\%LIB_FOLDER%,!RESULT_APP_NAME!\WEB-INF\%LIB_FOLDER%"
  for %%b in (!JAR_FOLDERS!) do (
    set "JAR_FOLDER=%%b"
    if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!JAR_FOLDER!\" (
      for /f "delims=" %%c in ('dir /a-d/b "%DEPLOY_PROJECT_DIR%\%LIB_FOLDER%\%LIB_DEL_FOLDER%" ^| findstr /R ".*\.jar$"') do (
        set "RESULT_JAR_FILENAME=%%c"
        if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!JAR_FOLDER!\!RESULT_JAR_FILENAME!" (
          echo 从应用[!RESULT_APP_NAME!]中删除jar包[!RESULT_JAR_FILENAME!]
          del /f /s /q "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!JAR_FOLDER!\!RESULT_JAR_FILENAME!"
          set "RESULT_DEL_JAR_FILES=!RESULT_DEL_JAR_FILES!%APP_SEPARATOR%!RESULT_JAR_FILENAME!"
				)
      )
    )
  )
  echo.
  if not "!RESULT_DEL_JAR_FILES!"=="" (
     set "RESULT_DEL_JAR_FILES=!RESULT_DEL_JAR_FILES:~1!"
     set "RESULT_DEL_APP_NAMES=!RESULT_DEL_APP_NAMES!%APP_SEPARATOR%!RESULT_APP_NAME!"
     echo 完成jar包[!RESULT_DEL_JAR_FILES!]的删除.
  ) else (
    echo 目录[!JAR_FOLDERS!]不存在，无需同步删除的jar包
  )
)
echo.
if not "%RESULT_DEL_APP_NAMES%"=="" (
  set "RESULT_DEL_APP_NAMES=!RESULT_DEL_APP_NAMES:~1!"
  echo 综述,完成从应用[!RESULT_DEL_APP_NAMES!]删除jar包
) else (
  echo 综述,没有完成[%RESULT_APP_NAMES%]的jar包删除
)
cd /d "%DEPLOY_PROJECT_DIR%"
goto :end


rem 修改应用中的配置文件bootstrap.yml
:modifyBootStrapYml
set "BOOTSTRAP_FILE=bootstrap.yml"
call :initAppNames "getAppFolders" "修改配置文件[%BOOTSTRAP_FILE%]的应用名称"
echo 【待修改配置文件[%BOOTSTRAP_FILE%]的应用列表[%RESULT_APP_NAMES%]】
call :validatePassword "修改配置文件[%BOOTSTRAP_FILE%]到上述应用"
if "%CMD_MODE%"=="0" (
  set /p "BOOTSTRAP_ORIGINAL_CONTENT=【请输入[%BOOTSTRAP_FILE%]文件需要替换前的内容】:"
  set /p "BOOTSTRAP_NEW_CONTENT=【请输入[%BOOTSTRAP_FILE%]文件需要替换后的内容】:"
)
if "%BOOTSTRAP_ORIGINAL_CONTENT%"=="" (
  echo 替换前的内容为空,请确认.
  goto :end
)
if "%BOOTSTRAP_NEW_CONTENT%"=="" (
  echo 替换后的内容为空,请确认.
  goto :end
)
cd /d "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%"
set "RESULT_MODIFY_APP_NAMES="
for %%a in (%RESULT_APP_NAMES%) do (
  set "RESULT_APP_NAME=%%a"
  echo.
  echo --------------------应用[!RESULT_APP_NAME!]:修改配置文件%BOOTSTRAP_FILE%--------------------
  set "RESULT_MODIFY_BOOTSTRAP_FILES="
  set "BOOTSTRAP_CONF_FOLDERS=!RESULT_APP_NAME!\%CONF_FOLDER%,!RESULT_APP_NAME!\%CONF_FOLDER%\config"
  for %%b in (!BOOTSTRAP_CONF_FOLDERS!) do (
    set "BOOTSTRAP_CONF_FOLDER=%%b"
    if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!BOOTSTRAP_CONF_FOLDER!\" (
      if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!BOOTSTRAP_CONF_FOLDER!\%BOOTSTRAP_FILE%" (
        cd /d "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!BOOTSTRAP_CONF_FOLDER!"
        for /f "tokens=*" %%i in ('dir /b /s /a:-d %BOOTSTRAP_FILE%') do (
		        powershell -Command "(gc %%i -encoding UTF8 ) -replace '!BOOTSTRAP_ORIGINAL_CONTENT!', '!BOOTSTRAP_NEW_CONTENT!' | Out-File -Encoding UTF8 %%i"
		    )
        set "RESULT_MODIFY_BOOTSTRAP_FILES=!RESULT_MODIFY_BOOTSTRAP_FILES!%APP_SEPARATOR%%BOOTSTRAP_FILE%"
      )
    )
  )
  if not "!RESULT_MODIFY_BOOTSTRAP_FILES!"=="" (
    set "RESULT_MODIFY_BOOTSTRAP_FILES=!RESULT_MODIFY_BOOTSTRAP_FILES:~1!"
    set "RESULT_MODIFY_APP_NAMES=!RESULT_MODIFY_APP_NAMES!%APP_SEPARATOR%!RESULT_APP_NAME!"
    echo 完成配置文件[%BOOTSTRAP_FILE%]的内容替换.
  ) else (
    echo 配置文件[%BOOTSTRAP_FILE%]不存在，无需替换内容.
  )
)
echo.
if not "%RESULT_MODIFY_APP_NAMES%"=="" (
  set "RESULT_MODIFY_APP_NAMES=!RESULT_MODIFY_APP_NAMES:~1!"
  echo 综述,完成应用[!RESULT_MODIFY_APP_NAMES!]下的配置文件[%BOOTSTRAP_FILE%]中的内容替换
) else (
  echo 综述,没有完成应用[%RESULT_APP_NAMES%]的配置文件[%BOOTSTRAP_FILE%]中的内容替换
)
cd /d "%DEPLOY_PROJECT_DIR%"
goto :end


rem 拷贝bootstray.yml到应用
:copyBootStrapYml
set "BOOTSTRAP_FILE=bootstrap.yml"
if not exist "%DEPLOY_PROJECT_DIR%\%CONF_FOLDER%\%BOOTSTRAP_FILE%" (
  echo 文件[%DEPLOY_PROJECT_DIR%\%CONF_FOLDER%\%BOOTSTRAP_FILE%]不存在,请项目组自行拷贝.
  goto :end
)
call :initAppNames "getAppFolders" "拷贝配置文件%BOOTSTRAP_FILE%的应用名称"
echo 【待拷贝配置文件[%BOOTSTRAP_FILE%]的应用列表[%RESULT_APP_NAMES%]】
call :validatePassword "拷贝配置文件[%BOOTSTRAP_FILE%]到上述应用"
cd /d "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%"
set "RESULT_COPY_APP_NAMES="
for %%a in (%RESULT_APP_NAMES%) do (
  set "RESULT_APP_NAME=%%a"
  echo.
  echo --------------------应用[!RESULT_APP_NAME!]:拷贝配置文件%BOOTSTRAP_FILE%--------------------
  set "RESULT_COPY_BOOTSTRAP_FILES="
  set "BOOTSTRAP_CONF_FOLDERS=!RESULT_APP_NAME!\%CONF_FOLDER%,!RESULT_APP_NAME!\%CONF_FOLDER%\config"
  for %%b in (!BOOTSTRAP_CONF_FOLDERS!) do (
    set "BOOTSTRAP_CONF_FOLDER=%%b"
    if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!BOOTSTRAP_CONF_FOLDER!\" (
      if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!BOOTSTRAP_CONF_FOLDER!\%BOOTSTRAP_FILE%" (
        copy /Y "%DEPLOY_PROJECT_DIR%\%CONF_FOLDER%\%BOOTSTRAP_FILE%" "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!BOOTSTRAP_CONF_FOLDER!"
        set "RESULT_COPY_BOOTSTRAP_FILES=!RESULT_COPY_BOOTSTRAP_FILES!%APP_SEPARATOR%%BOOTSTRAP_FILE%"
      )
    )
  )
  if not "!RESULT_COPY_BOOTSTRAP_FILES!"=="" (
    set "RESULT_COPY_BOOTSTRAP_FILES=!RESULT_COPY_BOOTSTRAP_FILES:~1!"
    set "RESULT_COPY_APP_NAMES=!RESULT_COPY_APP_NAMES!%APP_SEPARATOR%!RESULT_APP_NAME!"
    echo 完成配置文件[%BOOTSTRAP_FILE%]的拷贝.
  ) else (
    echo 配置文件[%BOOTSTRAP_FILE%]不存在，无需拷贝.
  )
)
echo.
if not "%RESULT_COPY_APP_NAMES%"=="" (
  set "RESULT_COPY_APP_NAMES=!RESULT_COPY_APP_NAMES:~1!"
  echo 综述,完成配置文件[%BOOTSTRAP_FILE%]到应用[!RESULT_COPY_APP_NAMES!]的拷贝.
) else (
  echo 综述,没有完成应用[%RESULT_APP_NAMES%]的配置文件[%BOOTSTRAP_FILE%]拷贝
)
cd /d "%DEPLOY_PROJECT_DIR%"
goto :end


rem 应用服务启动
:startApp
call :checkJdk
rem 不允许命令行模式调用
set "CMD_MODE=0"
call :initAppNames "getAppFolders" "启动服务的应用列表"
echo 【待启动服务的应用列表[%RESULT_APP_NAMES%]】
call :validatePassword "启动上述应用的服务"
cd /d "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%"
set "START_SCRIPTS_NAME=startup.bat"
set "RESULT_START_APP_NAMES="
for %%a in (%RESULT_APP_NAMES%) do (
  set "RESULT_APP_NAME=%%a"
  set "TEMP_APP_HOME=%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!RESULT_APP_NAME!"
  set "START_SCRIPTS_EXISTS=0"
  echo.
  echo --------------------应用[!RESULT_APP_NAME!]:启动服务--------------------
  if exist "!TEMP_APP_HOME!\bin\" (
    if exist "!TEMP_APP_HOME!\bin\%START_SCRIPTS_NAME%" (
      set "START_SCRIPTS_EXISTS=1"
    )
  )
  if not "!START_SCRIPTS_EXISTS!"=="1" (
    echo 应用[!RESULT_APP_NAME!]下的bin目录不存在启动脚本[%START_SCRIPTS_NAME%],忽略启动.
  )else (
    set "START_APP_FLAG=0"
    rem 判断应用的java进程是否存在
    for /f "tokens=1" %%a in ('jps -v ^| findstr "\-Dbasedir=!TEMP_APP_HOME:\=\\!\\"') do (
      set "START_APP_FLAG=1"
    )
    if "!START_APP_FLAG!"=="1" (
      echo 应用[!RESULT_APP_NAME!]已启动,忽略跳过.
    ) else (
      rem 启动应用脚本
      cd /d "!TEMP_APP_HOME!\bin" & start %START_SCRIPTS_NAME%
      rem 判断应用的java进程是否存在
      cd /d "%JAVA_HOME%\bin"
      for /l %%i in (1,1,10) do (
        if "!START_APP_FLAG!"=="0" (
          timeout /t 2
          echo 第%%i次检测应用[!RESULT_APP_NAME!]的服务启动状态。
          for /f "tokens=1" %%a in ('jps -v ^| findstr "\-Dbasedir=!TEMP_APP_HOME:\=\\!\\"') do (
            set "START_APP_FLAG=1"
            echo 完成应用[!RESULT_APP_NAME!]服务的启动
          )
        )
      )
    )
    if "!START_APP_FLAG!"=="1" (
      set "RESULT_START_APP_NAMES=!RESULT_START_APP_NAMES!%APP_SEPARATOR%!RESULT_APP_NAME!"
    )
  )
)
echo.
if not "%RESULT_START_APP_NAMES%"=="" (
  set "RESULT_START_APP_NAMES=%RESULT_START_APP_NAMES:~1%"
  echo 综述,完成应用[!RESULT_START_APP_NAMES!]的启动
) else (
  echo 综述,没有完成应用[%RESULT_APP_NAMES%]的服务启动
)
cd /d "%DEPLOY_PROJECT_DIR%"
goto :end


rem 应用服务停止
:stopApp
call :checkJdk
rem 不允许命令行模式调用
set "CMD_MODE=0"
call :initAppNames "getAppFolders" "停止服务的应用列表"
echo 【待停止服务的应用列表[%RESULT_APP_NAMES%]】
call :validatePassword "停止上述应用的服务"
cd /d "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%"
set "RESULT_STOP_APP_NAMES="
for %%a in (%RESULT_APP_NAMES%) do (
  set "RESULT_APP_NAME=%%a"
  echo.
  echo --------------------应用[!RESULT_APP_NAME!]:停止服务--------------------
  set "TEMP_APP_HOME=%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!RESULT_APP_NAME!"
  cd /d "%JAVA_HOME%\bin"
  set "APP_PID="
  for /f "tokens=1" %%b in ('jps -v ^| findstr "\-Dbasedir=!TEMP_APP_HOME:\=\\!\\"') do (
    set "APP_PID=%%b"
    TASKKILL /F /PID !APP_PID!
    if exist "!TEMP_APP_HOME!\bin\application.pid" (
      del /f /s /q "!TEMP_APP_HOME!\bin\application.pid"
    )
    set "RESULT_STOP_APP_NAMES=!RESULT_STOP_APP_NAMES!%APP_SEPARATOR%!RESULT_APP_NAME!"
    echo 完成应用[!RESULT_APP_NAME!]服务的停止
  )
  if "!APP_PID!"=="" (
    echo 应用[!RESULT_APP_NAME!]未启动
  )
  timeout /t 2
)
echo.
if not "%RESULT_STOP_APP_NAMES%"=="" (
  set "RESULT_STOP_APP_NAMES=%RESULT_STOP_APP_NAMES:~1%"
  echo 综述,完成应用[!RESULT_STOP_APP_NAMES!]的停止
) else (
  echo 综述,没有完成应用[%RESULT_APP_NAMES%]的服务停止
)
cd /d "%DEPLOY_PROJECT_DIR%"
goto :end


rem Docker镜像构建
:buildAppDocker
call :checkDocker
call :initAppNames "getAppFolders" "构建Docker镜像的应用名称"
echo 【待构建Docker镜像的应用列表[%RESULT_APP_NAMES%]
call :validatePassword "构建上述应用的Docker镜像"
set "CURRENT_HOUR=%time:~0,2%"
set "CURRENT_HOUR=%CURRENT_HOUR: =0%"
set "CURRENT_TIME=%date:~0,4%%date:~5,2%%date:~8,2%.%CURRENT_HOUR%%time:~3,2%%"
if "%CMD_MODE%"=="0" (
  set /p "DOCKER_REPOSITORY_URL=【请输入容器镜像的仓库,为空默认为[%APP_DOCKER_REPOSITORY_URL%]】:"
	set /p "DOCKER_REPOSITORY_NAMESPACE=【请输入容器镜像的应用命名空间,为空默认为[%APP_DOCKER_REPOSITORY_NAMESPACE%]】:"
  if "%APP_DOCKER_VERSION_WITH_DATE%"=="0" (
    set /p "DOCKER_BUILD_VERSION=【请输入构建Docker镜像的版本号，为空默认为[%APP_VERSION%]】:"
  ) else (
    set /p "DOCKER_BUILD_VERSION=【请输入构建Docker镜像的版本号，为空默认为[%APP_VERSION%-%CURRENT_TIME%]】:"
  )
)
if "%DOCKER_REPOSITORY_URL%"=="" (
  set "DOCKER_REPOSITORY_URL=%APP_DOCKER_REPOSITORY_URL%"
)
if "%DOCKER_REPOSITORY_NAMESPACE%"=="" (
  set "DOCKER_REPOSITORY_NAMESPACE=%APP_DOCKER_REPOSITORY_NAMESPACE%"
)
if "%DOCKER_BUILD_VERSION%"=="" (
  if "%APP_DOCKER_VERSION_WITH_DATE%"=="0" (
    set "DOCKER_BUILD_VERSION=%APP_VERSION%"
  ) else (
    set "DOCKER_BUILD_VERSION=%APP_VERSION%-%CURRENT_TIME%"
  )
)
set "CONFIRM_FLAG=1"
if "%CMD_MODE%"=="0" (
  set /p "CONFIRM_FLAG=【确认构建应用列表[%RESULT_APP_NAMES%]的Docker镜像吗? 1-是;其他-否】:"
) else (
  set "CONFIRM_FLAG=1"
)
if not "%CONFIRM_FLAG%"=="1" (
  goto :end
)
cd /d "%DEPLOY_PROJECT_DIR%\%DOCKERFILE_SCRIPTS_DIRECTORY%"
set "RESULT_DOCKER_APP_NAMES="
for %%a in (%RESULT_APP_NAMES%) do (
  set "RESULT_APP_NAME=%%a"
  set "DOCKER_IMAGE_NAME=!RESULT_APP_NAME:-%APP_VERSION%=!"
  echo.
  echo --------------------应用文件[!RESULT_APP_NAME!]:Docker镜像构建--------------------
  if not exist "%DEPLOY_PROJECT_DIR%\%DOCKERFILE_SCRIPTS_DIRECTORY%\%DOCKERFILE_SCRIPTS_DIRECTORY%-!DOCKER_IMAGE_NAME!" (
    echo 目录[%DOCKERFILE_SCRIPTS_DIRECTORY%]下不存在Dockerfile文件[%DOCKERFILE_SCRIPTS_DIRECTORY%-!DOCKER_IMAGE_NAME!]!
  )else (
    if not exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!RESULT_APP_NAME!" (
      echo 目录[%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%]下不存在待构建镜像的应用[!RESULT_APP_NAME!]!"
    )else (
      set "DOCKER_NEED_BUILD_FLAG=1"
      set "SEARCH_DOCKER_IMAGE_EXISTS=0"
      for /f "tokens=2 delims= " %%t in ('docker images ^| findstr /R "%DOCKER_REPOSITORY_URL%/%DOCKER_REPOSITORY_NAMESPACE%/!DOCKER_IMAGE_NAME!" ^| findstr /R "%DOCKER_BUILD_VERSION%"') do (
        set "SEARCH_DOCKER_IMAGE_EXISTS=1"
      )
      if "!SEARCH_DOCKER_IMAGE_EXISTS!"=="1" (
        if "%APP_DOCKER_OVERWRITE_FLAG%"=="0" (
          echo [REPOSITORY=%DOCKER_REPOSITORY_URL%/%DOCKER_REPOSITORY_NAMESPACE%/!DOCKER_IMAGE_NAME!, TAG=%DOCKER_BUILD_VERSION%]的应用镜像已存在,跳过构建.
          set "DOCKER_NEED_BUILD_FLAG=0"
        ) else (
          echo [REPOSITORY=%DOCKER_REPOSITORY_URL%/%DOCKER_REPOSITORY_NAMESPACE%/!DOCKER_IMAGE_NAME!, TAG=%DOCKER_BUILD_VERSION%]的应用镜像已存在,开始删除.
          call docker rmi "%DOCKER_REPOSITORY_URL%/%DOCKER_REPOSITORY_NAMESPACE%/!DOCKER_IMAGE_NAME!:%DOCKER_BUILD_VERSION%"
          echo 完成应用镜像[REPOSITORY=%DOCKER_REPOSITORY_URL%/%DOCKER_REPOSITORY_NAMESPACE%/!DOCKER_IMAGE_NAME!, TAG=%DOCKER_BUILD_VERSION%]删除.
        )
      )
      if "!APP_DOCKER_OVERWRITE_FLAG!"=="1" (
        set "DOCKER_BUILD_DIR=%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!RESULT_APP_NAME!"
        rem 带tomcat中间件的应用在docker构建时，设置构建目录为webapps下的应用部署包目录
        if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!RESULT_APP_NAME!\bin\" (
          if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!RESULT_APP_NAME!\webapps\" (
            if exist "%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!RESULT_APP_NAME!\webapps\!DOCKER_IMAGE_NAME!\" (
              set "DOCKER_BUILD_DIR=%DEPLOY_PROJECT_DIR%\%APP_UNZIP_FOLDER%\%APP_VERSION%\!RESULT_APP_NAME!\webapps\!DOCKER_IMAGE_NAME!"
              if not exist "%DEPLOY_PROJECT_DIR%\%DOCKERFILE_SCRIPTS_DIRECTORY%\%DOCKERFILE_CONF_DIRECTORY%\!DOCKER_IMAGE_NAME!\" (
                powershell -Command "New-Item -ItemType \"directory\" -Path \"%DEPLOY_PROJECT_DIR%\%DOCKERFILE_SCRIPTS_DIRECTORY%\%DOCKERFILE_CONF_DIRECTORY%\!DOCKER_IMAGE_NAME!\""
              )
            )
          )
        )
        if exist "%DEPLOY_PROJECT_DIR%\%DOCKERFILE_SCRIPTS_DIRECTORY%\%DOCKERFILE_CONF_DIRECTORY%\!DOCKER_IMAGE_NAME!\" (
          cd %DOCKERFILE_CONF_DIRECTORY%
          echo 复制Docker镜像应用[!DOCKER_IMAGE_NAME!]的附加配置目录[!DOCKER_IMAGE_NAME!-%DOCKERFILE_CONF_DIRECTORY%]
          powershell -Command "Copy-Item \"%DEPLOY_PROJECT_DIR%\%DOCKERFILE_SCRIPTS_DIRECTORY%\%DOCKERFILE_CONF_DIRECTORY%\!DOCKER_IMAGE_NAME!\" \"!DOCKER_BUILD_DIR!\!DOCKER_IMAGE_NAME!-%DOCKERFILE_CONF_DIRECTORY%\" -recurse"
          echo 完成拷贝Docker镜像应用[!DOCKER_IMAGE_NAME!]的附加配置目录
          cd ..
        )
        echo 开始构建Docker镜像应用[!DOCKER_IMAGE_NAME!]
        call docker build --build-arg APP_BUILD_VERSION="%APP_VERSION%" --build-arg APP_BUILD_TIME="%CURRENT_TIME%" -f %DOCKERFILE_SCRIPTS_DIRECTORY%-!DOCKER_IMAGE_NAME! -t "%DOCKER_REPOSITORY_URL%/%DOCKER_REPOSITORY_NAMESPACE%/!DOCKER_IMAGE_NAME!:%DOCKER_BUILD_VERSION%" "!DOCKER_BUILD_DIR!"
        echo 完成构建Docker镜像应用[!DOCKER_IMAGE_NAME!]
        if exist "!DOCKER_BUILD_DIR!\!DOCKER_IMAGE_NAME!-%DOCKERFILE_CONF_DIRECTORY%\" (
          echo 开始删除Docker镜像应用[!DOCKER_IMAGE_NAME!]的附加配置目录[!DOCKER_IMAGE_NAME!-%DOCKERFILE_CONF_DIRECTORY%]
          powershell -Command "Remove-Item -Path \"!DOCKER_BUILD_DIR!\!DOCKER_IMAGE_NAME!-%DOCKERFILE_CONF_DIRECTORY%\" -recurse"
          echo 完成删除Docker镜像应用[!DOCKER_IMAGE_NAME!]的附加配置目录[!DOCKER_IMAGE_NAME!-%DOCKERFILE_CONF_DIRECTORY%]
        )
        set "RESULT_DOCKER_APP_NAMES=!RESULT_DOCKER_APP_NAMES!%APP_SEPARATOR%!RESULT_APP_NAME!" 
      )
    )
  )
)
echo.
if not "%RESULT_DOCKER_APP_NAMES%"=="" (
  set "RESULT_DOCKER_APP_NAMES=%RESULT_DOCKER_APP_NAMES:~1%"
  echo 综述,完成应用[!RESULT_DOCKER_APP_NAMES!]的Docker镜像构建
) else (
  echo 综述,没有完成应用[%RESULT_APP_NAMES%]的Docker镜像构建
)
cd /d "%DEPLOY_PROJECT_DIR%"
goto :end


rem Docker镜像推送
:pushAppDocker
call :checkDocker
call :initAppNames "getAppFolders" "推送Docker镜像的应用名称"
echo 【待推送Docker镜像的应用列表[%RESULT_APP_NAMES%]
call :validatePassword "推送上述应用的Docker镜像"
if "%CMD_MODE%"=="0" (
	set /p "DOCKER_REPOSITORY_URL=【请输入容器镜像的仓库,为空默认为[%APP_DOCKER_REPOSITORY_URL%]】:"
	set /p "DOCKER_REPOSITORY_NAMESPACE=【请输入容器镜像的应用命名空间,为空默认为[%APP_DOCKER_REPOSITORY_NAMESPACE%]】:"
  if "%APP_DOCKER_VERSION_WITH_DATE%"=="0" (
    set /p "DOCKER_BUILD_VERSION=【请输入推送Docker镜像的版本号，为空默认为[%APP_VERSION%]】:"
  ) else (
    set /p "DOCKER_BUILD_VERSION=【请输入推送Docker镜像的版本号，为空默认为[%APP_VERSION%-%CURRENT_TIME%]】:"
  )
)
if "%DOCKER_REPOSITORY_URL%"=="" (
  set "DOCKER_REPOSITORY_URL=%APP_DOCKER_REPOSITORY_URL%"
)
if "%DOCKER_REPOSITORY_NAMESPACE%"=="" (
	set "DOCKER_REPOSITORY_NAMESPACE=%APP_DOCKER_REPOSITORY_NAMESPACE%"
)
if "%DOCKER_BUILD_VERSION%"=="" (
  if "%APP_DOCKER_VERSION_WITH_DATE%"=="0" (
    set "DOCKER_BUILD_VERSION=%APP_VERSION%"
  ) else (
    set "DOCKER_BUILD_VERSION=%APP_VERSION%-%CURRENT_TIME%"
  )
)
echo.
echo 【推送镜像前请确保已成功登录Docker镜像仓库[%DOCKER_REPOSITORY_URL%]
echo.
set "CONFIRM_FLAG=0"
if "%CMD_MODE%"=="0" (
  set /p "CONFIRM_FLAG=【确认需要推送应用列表[%RESULT_APP_NAMES%]的Docker镜像吗? 1-是;其他-否】:"
) else (
  set "CONFIRM_FLAG=1"
)
if not "%CONFIRM_FLAG%"=="1" (
  goto :end
)
set "RESULT_DOCKER_APP_NAMES="
for %%a in (!RESULT_APP_NAMES!) do (
  set "RESULT_APP_NAME=%%a"
  set "DOCKER_IMAGE_NAME=!RESULT_APP_NAME:-%APP_VERSION%=!"
  echo.
  echo --------------------应用文件[!RESULT_APP_NAME!]:Docker镜像推送--------------------
  set "SEARCH_DOCKER_IMAGE_EXISTS=0"
  for /f "tokens=2 delims= " %%t in ('docker images ^| findstr /R "%DOCKER_REPOSITORY_URL%/%DOCKER_REPOSITORY_NAMESPACE%/!DOCKER_IMAGE_NAME!" ^| findstr /R "%DOCKER_BUILD_VERSION%"') do (
    set "SEARCH_DOCKER_IMAGE_EXISTS=1"
  )
  if "!SEARCH_DOCKER_IMAGE_EXISTS!"=="1" (
    rem push镜像到镜像仓库
    echo 推送[REPOSITORY=%DOCKER_REPOSITORY_URL%/%DOCKER_REPOSITORY_NAMESPACE%/!DOCKER_IMAGE_NAME!, TAG=%DOCKER_BUILD_VERSION%]的应用镜像
    call docker push "%DOCKER_REPOSITORY_URL%/%DOCKER_REPOSITORY_NAMESPACE%/!DOCKER_IMAGE_NAME!:%DOCKER_BUILD_VERSION%"
    set "RESULT_DOCKER_APP_NAMES=!RESULT_DOCKER_APP_NAMES!%APP_SEPARATOR%!DOCKER_IMAGE_NAME!"
    echo 完成[REPOSITORY=%DOCKER_REPOSITORY_URL%/%DOCKER_REPOSITORY_NAMESPACE%/!DOCKER_IMAGE_NAME!, TAG=%DOCKER_BUILD_VERSION%]的应用Docker镜像推送
  ) else (
    echo 未能找到[REPOSITORY=%DOCKER_REPOSITORY_URL%/%DOCKER_REPOSITORY_NAMESPACE%/!DOCKER_IMAGE_NAME!, TAG=%DOCKER_BUILD_VERSION%]的应用Docker镜像
  )
)
echo.
if not "%RESULT_DOCKER_APP_NAMES%"=="" (
  set "RESULT_DOCKER_APP_NAMES=%RESULT_DOCKER_APP_NAMES:~1%"
  echo 综述,完成镜像名称为[!RESULT_DOCKER_APP_NAMES!],版本号为[%DOCKER_BUILD_VERSION%]的Docker镜像推送
) else (
  echo 综述,没有完成镜像名称为[%RESULT_APP_NAMES%],版本号为[%DOCKER_BUILD_VERSION%]的Docker镜像推送
)
goto :end


rem 登录Docker仓库
:loginAppDocker
call :checkDocker
if "%CMD_MODE%"=="0" (
  set /p "DOCKER_REPOSITORY_URL=【请输入容器镜像仓库的地址,为空默认为[%APP_DOCKER_REPOSITORY_URL%]】:"
  set /p "DOCKER_REPOSITORY_USERNAME=【请输入容器镜像仓库的用户名,为空默认为[%APP_DOCKER_REPOSITORY_USERNAME%]】:"
  set /p "DOCKER_REPOSITORY_PASSWORD=【请输入容器镜像仓库的密码】:"
)
if "%DOCKER_REPOSITORY_URL%"=="" (
  set "DOCKER_REPOSITORY_URL=%APP_DOCKER_REPOSITORY_URL%"
)
if "%DOCKER_REPOSITORY_USERNAME%"=="" (
  set "DOCKER_REPOSITORY_USERNAME=%APP_DOCKER_REPOSITORY_USERNAME%"
)
echo.
echo --------------------登录Docker镜像仓库:%DOCKER_REPOSITORY_URL% --------------------
if "%DOCKER_REPOSITORY_PASSWORD%"=="" (
  echo 容器镜像仓库的密码不能为空
) else (
  rem 登录docker镜像仓库
  set "DOCKER_LOGIN_FLAG=0"
  for /f "tokens=2 delims= " %%t in ('docker login -u "%DOCKER_REPOSITORY_USERNAME%" -p "%DOCKER_REPOSITORY_PASSWORD%" "%DOCKER_REPOSITORY_URL%" ^| findstr /R "Login Succeeded"') do (
    set "DOCKER_LOGIN_FLAG=1"
  )
  if "!DOCKER_LOGIN_FLAG!"=="1" (
    echo 看到提示消息【 Login Succeeded 】，说明登录Docker镜像仓库[%DOCKER_REPOSITORY_URL%]成功了.
  ) else (
    echo 登录Docker镜像仓库[%DOCKER_REPOSITORY_URL%]失败.
  )
)
goto :end


rem 登出Docker仓库
:logoutAppDocker
call :checkDocker
call :validatePassword "登出上述的Docker镜像仓库"
if "%CMD_MODE%"=="0" (
  set /p "DOCKER_REPOSITORY_URL=【请输入容器镜像仓库的地址,为空默认为[%APP_DOCKER_REPOSITORY_URL%]】:"
)
if "%DOCKER_REPOSITORY_URL%"=="" (
  set "DOCKER_REPOSITORY_URL=%APP_DOCKER_REPOSITORY_URL%"
)
echo.
echo --------------------登出Docker镜像仓库:%DOCKER_REPOSITORY_URL% --------------------
rem 登出docker镜像仓库
set "DOCKER_LOGOUT_FLAG=0"
for /f "tokens=2 delims= " %%t in ('docker logout "%DOCKER_REPOSITORY_URL%" ^| findstr /R "Removing login credentials for %DOCKER_REPOSITORY_URL%"') do (
  set "DOCKER_LOGOUT_FLAG=1"
)
if "%DOCKER_LOGOUT_FLAG%"=="1" (
  echo 看到提示消息【 Removing login credentials for %DOCKER_REPOSITORY_URL% 】，说明已成功登出Docker镜像仓库[%DOCKER_REPOSITORY_URL%]了.
) else (
  echo 登出Docker镜像仓库[%DOCKER_REPOSITORY_URL%]失败.
)
goto :end


:setBuildParam
rem 不允许命令行模式调用
set "CMD_MODE=0"
echo 【设置构建参数】
call :validatePassword "设置构建参数"
if "%CMD_MODE%"=="0" (
  set /p "INPUT_DOCKER_REPOSITORY_URL=【请输入容器镜像的仓库,为空默认为[%APP_DOCKER_REPOSITORY_URL%]】:"
  set /p "INPUT_DOCKER_REPOSITORY_NAMESPACE=【请输入容器镜像的应用命名空间,为空默认为[%APP_DOCKER_REPOSITORY_NAMESPACE%]】:"
  set /p "INPUT_APP_VERSION=【请输入应用版本号,为空默认为[%APP_VERSION%]】:"
  set /p "INPUT_ASSEMBLY_FORMAT=【请输入应用打包文件格式为空默认为[%ASSEMBLY_FORMAT%]】:"
  set /p "INPUT_APP_OPT_PASSWORD=【请输入操作新密码,为空则不修改】:"
  set /p "INPUT_APP_OPT_CONFIRM_PASSWORD=【请再次输入操作新密码,为空则不修改】:"
)
if not "%INPUT_DOCKER_REPOSITORY_URL%"=="" (
  set "APP_DOCKER_REPOSITORY_URL=%INPUT_DOCKER_REPOSITORY_URL%"
)
if not "%INPUT_DOCKER_REPOSITORY_NAMESPACE%"=="" (
  set "APP_DOCKER_REPOSITORY_NAMESPACE=%INPUT_DOCKER_REPOSITORY_NAMESPACE%"
)
if not "%INPUT_APP_VERSION%"=="" (
  set "APP_VERSION=%INPUT_APP_VERSION%"
)
if not "%INPUT_ASSEMBLY_FORMATA%"=="tar" (
  if not "%INPUT_ASSEMBLY_FORMATA%"=="tar.gz" (
    if not "%INPUT_ASSEMBLY_FORMATA%"=="dir" (
      set "INPUT_ASSEMBLY_FORMAT=%ASSEMBLY_FORMAT%"
    )
  )
)
set "ASSEMBLY_FORMAT=%INPUT_ASSEMBLY_FORMAT%"
if not "%INPUT_APP_OPT_PASSWORD%"=="" (
  if "%INPUT_APP_OPT_PASSWORD%"=="%INPUT_APP_OPT_CONFIRM_PASSWORD%" (
	  set "APP_OPT_PASSWORD=%INPUT_APP_OPT_PASSWORD%"
    echo 设置操作密码成功
	)
)
call :displaySettingParam


rem 显示构建参数
:displaySettingParam
echo [%APP_ID%] 主目录:%DEPLOY_PROJECT_DIR%
echo [%APP_ID%] 容器镜像的仓库地址:%APP_DOCKER_REPOSITORY_URL%
echo [%APP_ID%] 容器镜像的应用命名空间:%APP_DOCKER_REPOSITORY_NAMESPACE%
echo [%APP_ID%] 应用版本号:%APP_VERSION%
echo [%APP_ID%] 应用打包文件格式:%ASSEMBLY_FORMAT%
echo [%APP_ID%] Dockerfile构建脚本目录:%DOCKERFILE_SCRIPTS_DIRECTORY%
echo [%APP_ID%] Dockerfile配置文件目录:%DOCKERFILE_CONF_DIRECTORY%
echo [%APP_ID%] 应用解压根目录:%APP_UNZIP_FOLDER%
echo [%APP_ID%] 应用备份根目录:%APP_BACKUP_FOLDER%
goto :end


:help
echo.
echo -------------------------------------------------【功能参数说明】-------------------------------------------------
echo $  -f:功能代码                                                        -p:操作密码                                $
echo $                                                                                                                $
echo $  -v:应用版本                                                                                                   $
echo $  -a:应用打包格式                                                                                               $
echo $  -m:应用名称(例如: csp-admin)                                                                                  $
echo $  -k:jar包搜索关键字                                                                                            $
echo $  -o:bootstrap.yml替换前的内容                                       -n:bootstrap.yml替换后的内容               $
echo $                                                                                                                $
echo $  -R:容器镜像仓库地址                                                -N:容器镜像仓库命名空间                    $
echo $  -U:容器镜像仓库用户名                                              -P:容器镜像仓库密码                        $
echo $  -V:Docker镜像版本                                                                                             $
echo $                                                                                                                $
echo -------------------------------------------------【功能命令行调用】-----------------------------------------------
echo 11.应用文件列表        : %SCRIPT_FILE_NAME% -f "11" -p "操作密码" -v "版本号" -a "应用打包格式"
echo 12.应用文件夹列表      : %SCRIPT_FILE_NAME% -f "12" -p "操作密码" -v "版本号"
echo 13.解压应用            : %SCRIPT_FILE_NAME% -f "13" -p "操作密码" -v "版本号" -a "应用打包格式" -m "应用名称"
echo 21.应用赋权            : %SCRIPT_FILE_NAME% -f "21" -p "操作密码" -v "版本号" -m "应用名称"
echo 22.查找应用中的jar包   : %SCRIPT_FILE_NAME% -f "22" -p "操作密码" -v "版本号" -m "应用名称" -k "jar包搜索关键字"
echo 23.复制jar包到应用     : %SCRIPT_FILE_NAME% -f "23" -p "操作密码" -v "版本号" -m "应用名称"
echo 24.从应用中删除jar包   : %SCRIPT_FILE_NAME% -f "24" -p "操作密码" -v "版本号" -m "应用名称"
echo 25.修改bootstrap.yml   : %SCRIPT_FILE_NAME% -f "25" -p "操作密码" -v "版本号" -m "应用名称" -o "替换前的内容" -n "替换后的内容"
echo 26.拷贝bootstrap.yml   : %SCRIPT_FILE_NAME% -f "26" -p "操作密码" -v "版本号" -m "应用名称"
rem echo 31.应用服务启动        : %SCRIPT_FILE_NAME% -f "31" -p "操作密码" -v "版本号" -m "应用名称"
rem echo 32.应用服务停止        : %SCRIPT_FILE_NAME% -f "32" -p "操作密码" -v "版本号" -m "应用名称"
echo 41.构建Docker镜像      : %SCRIPT_FILE_NAME% -f "41" -p "操作密码" -v "版本号" -m "应用名称" -R "容器镜像仓库地址" -N "容器镜像仓库命名空间" -V "Docker镜像版本号"
echo 42.推送Docker镜像      : %SCRIPT_FILE_NAME% -f "42" -p "操作密码" -v "版本号" -m "应用名称" -R "容器镜像仓库地址" -N "容器镜像仓库命名空间" -V "Docker镜像版本号"
echo 43.登录Docker仓库      : %SCRIPT_FILE_NAME% -f "43" -R "容器镜像仓库地址" -U "容器镜像仓库用户名" -P "容器镜像仓库密码"
echo 44.登出Docker仓库      : %SCRIPT_FILE_NAME% -f "44" -p "操作密码" -R "容器镜像仓库地址"
echo  0.帮助(help)          : %SCRIPT_FILE_NAME% -f "0"
goto :end

:end
if "%CMD_MODE%"=="0" (
  echo.
  pause
  goto :init
) else (
  if "%CMD_MODE%"=="1" (
    pause
    cd /d "%DEPLOY_PROJECT_DIR%\bin"
    start "cmd.exe"
    exit
  )
)
goto :eof
