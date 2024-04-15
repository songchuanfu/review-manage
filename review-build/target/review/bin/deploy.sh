#!/bin/bash

## resolve links
PRG="$0"

# need this for relative symlinks
while [ -h "$PRG" ] ; do
  ls=$(ls -ld "$PRG")
  link=$(expr "$ls" : '.*-> \(.*\)$')
  if expr "$link" : '/.*' > /dev/null; then
    PRG="$link"
  else
    PRG="$(dirname "$PRG")/$link"
  fi
done

#设置项目的部署工程路径
DEPLOY_PROJECT_DIR="$(dirname "$PRG")/.."

# make it fully qualified
cd "$DEPLOY_PROJECT_DIR" || exit
DEPLOY_PROJECT_DIR="$(pwd)"

#定义变量:脚本文件名称、当前时间、配置文件目录、ini配置文件、lib包的目录变量
SCRIPT_FILE_NAME="deploy.sh"
CURRENT_TIME="$(date +%Y%m%d.%H%M)"
CONF_FOLDER="conf"
INI_FILE="config.ini"
LIB_FOLDER="lib"
LIB_ADD_FOLDER="add"
LIB_DEL_FOLDER="del"

#读取配置文件
function readTxt() {
  INI_FILE="$DEPLOY_PROJECT_DIR/$CONF_FOLDER/$INI_FILE"; ITEM_KEY="$1"
  local ITEM_VALUE=""
  ITEM_VALUE=$(grep -E "^${ITEM_KEY}[[:space:]]*=" "$INI_FILE" | awk -F"[[:space:]]*=[[:space:]]*" '{print $2}')
  echo "$ITEM_VALUE"
}

#读取配置文件中的变量并赋值
APP_ID=$(readTxt "APP_ID")
APP_VERSION=$(readTxt "APP_VERSION")
ASSEMBLY_FORMAT=$(readTxt "ASSEMBLY_FORMAT")
APP_SEPARATOR=$(readTxt "APP_SEPARATOR")
APP_UNZIP_FOLDER=$(readTxt "APP_UNZIP_FOLDER")
APP_BACKUP_FOLDER=$(readTxt "APP_BACKUP_FOLDER")
APP_CHOWN_USER_GROUP=$(readTxt "APP_CHOWN_USER_GROUP")
APP_DOCKER_REPOSITORY_URL=$(readTxt "APP_DOCKER_REPOSITORY_URL")
APP_DOCKER_REPOSITORY_NAMESPACE=$(readTxt "APP_DOCKER_REPOSITORY_NAMESPACE")
APP_DOCKER_REPOSITORY_USERNAME=$(readTxt "APP_DOCKER_REPOSITORY_USERNAME")
APP_DOCKER_VERSION_WITH_DATE=$(readTxt "APP_DOCKER_VERSION_WITH_DATE")
APP_DOCKER_OVERWRITE_FLAG=$(readTxt "APP_DOCKER_OVERWRITE_FLAG")
DOCKERFILE_SCRIPTS_DIRECTORY=$(readTxt "DOCKERFILE_SCRIPTS_DIRECTORY")
DOCKERFILE_CONF_DIRECTORY=$(readTxt "DOCKERFILE_CONF_DIRECTORY")
APP_OPT_PASSWORD=$(readTxt "APP_OPT_PASSWORD")
APP_OPT_PASSWORD_RETRY_TIMES=$(readTxt "APP_OPT_PASSWORD_RETRY_TIMES")

#是否命令行模式调用
CMD_MODE="0"

#应用名称，多个之间请用[,]隔开
APP_NAMES=""

#函数功能代码
FUNCTION_CODE=""

#操作密码
OPT_PASSWORD=""

#密码是否验证通过:1-是,0-否
PASSWORD_VALIDATE_FLAG="0"

#搜索jar包的关键词
SEARCH_JAR_FILE_NAMES=""

#bootstrap.yml替换前的内容、替换后的内容
BOOTSTRAP_ORIGINAL_CONTENT=""
BOOTSTRAP_NEW_CONTENT=""

#容器镜像仓库地址、命名空间、用户名、密码等信息
DOCKER_REPOSITORY_URL=""
DOCKER_REPOSITORY_NAMESPACE=""
DOCKER_REPOSITORY_USERNAME=""
DOCKER_REPOSITORY_PASSWORD=""
#Docker镜像的版本号
DOCKER_BUILD_VERSION=""

while getopts ":a:f:k:m:n:o:p:v:N:P:R:U:V:" opt
do
  case $opt in
    "a")
      ASSEMBLY_FORMAT="$OPTARG"
    ;;
    "f")
      FUNCTION_CODE="$OPTARG"
    ;;
    "k")
      SEARCH_JAR_FILE_NAMES="$OPTARG"
    ;;
    "m")
      APP_NAMES="$OPTARG"
    ;;
    "n")
      BOOTSTRAP_NEW_CONTENT="$OPTARG"
    ;;
    "o")
      BOOTSTRAP_ORIGINAL_CONTENT="$OPTARG"
    ;;
    "p")
      OPT_PASSWORD="$OPTARG"
    ;;
    "v")
      APP_VERSION="$OPTARG"
    ;;
    "N")
      DOCKER_REPOSITORY_NAMESPACE="$OPTARG"
    ;;    
    "P")
      DOCKER_REPOSITORY_PASSWORD="$OPTARG"
    ;;
    "R")
      DOCKER_REPOSITORY_URL="$OPTARG"
    ;;
    "U")
      DOCKER_REPOSITORY_USERNAME="$OPTARG"
    ;;
    "V")
      DOCKER_BUILD_VERSION="$OPTARG"
    ;;
    ?)
      echo "opt:$opt"
      echo "Unknown parameter"
      exit 1
    ;;
  esac
done

if [ "$ASSEMBLY_FORMAT" != "tar" ] && [ "$ASSEMBLY_FORMAT" != "tar.gz" ] && [ "$ASSEMBLY_FORMAT" != "dir" ]; then
  ASSEMBLY_FORMAT="zip"
fi
if [ -n "$FUNCTION_CODE" ]; then
  CMD_MODE="1"
fi

#检测是否安装了JDK
function checkJdk(){
  if ! java -version >/dev/null 2>&1; then
    echo "jdk未安装，请检查确认."
    end
  fi
}

#检测是否安装了Docker
function checkDocker(){
  if ! docker --version >/dev/null 2>&1; then
    echo "Docker未安装，请检查确认."
    end
  fi
  if ! docker ps -a >/dev/null 2>&1; then
    echo "Docker未启动，请检查确认."
    end
  fi
}

#获取应用文件名称列表
function getAppFiles()
{
  local INPUT_APP_NAMES="$1"
  local APP_FILE_NAMES
  local TARGET_APP_NAMES=""
  if [ -z "$INPUT_APP_NAMES" ]; then
    INPUT_APP_NAMES="all"
  fi
  cd "$DEPLOY_PROJECT_DIR/$ASSEMBLY_FORMAT/$APP_VERSION" || exit 
  case $INPUT_APP_NAMES in
    "all")
      if [ "$ASSEMBLY_FORMAT" == "dir" ]; then
        APP_FILE_NAMES=$(find . -maxdepth 1 -name "*-$APP_VERSION" -type d)
      else
        APP_FILE_NAMES=$(find . -maxdepth 1 -name "*-$APP_VERSION.$ASSEMBLY_FORMAT" -type f)
      fi
      for APP_FILE_NAME in $APP_FILE_NAMES
      do
        TARGET_APP_NAMES="${TARGET_APP_NAMES}${APP_SEPARATOR}${APP_FILE_NAME##*/}"
      done
    ;;
    *)
      for var in ${INPUT_APP_NAMES//${APP_SEPARATOR}/ }
      do
        if [ "$ASSEMBLY_FORMAT" == "dir" ]; then
          APP_FILE_NAMES=$(find . -maxdepth 1 -name "$var-$APP_VERSION" -type d)
        else
          APP_FILE_NAMES=$(find . -maxdepth 1 -name "$var-$APP_VERSION.$ASSEMBLY_FORMAT" -type f)
        fi
        for APP_FILE_NAME in $APP_FILE_NAMES
        do
          TARGET_APP_NAMES="${TARGET_APP_NAMES}${APP_SEPARATOR}${APP_FILE_NAME##*/}"
        done
      done
    ;;
  esac
  cd "$DEPLOY_PROJECT_DIR" || exit
  if [ -n "$TARGET_APP_NAMES" ]; then
    TARGET_APP_NAMES=${TARGET_APP_NAMES:1}
  fi
  echo "$TARGET_APP_NAMES"
  return $?
}

#获取应用文件夹名称列表
function getAppFolders()
{
  local INPUT_APP_NAMES="$1"
  local TARGET_APP_FOLDERS=""
  if [ -z "$INPUT_APP_NAMES" ]; then
    INPUT_APP_NAMES="all"
  fi
  if [ -d "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER" ] && [ -d "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" ]; then
    cd "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" || exit
    local APP_FOLDERS
    case $INPUT_APP_NAMES in
      "all")
        APP_FOLDERS=$(find . -maxdepth 1 -name "*-$APP_VERSION" -type d)
        for APP_FOLDER in $APP_FOLDERS
        do
          TARGET_APP_FOLDERS="${TARGET_APP_FOLDERS}${APP_SEPARATOR}${APP_FOLDER##*/}"
        done
      ;;
      *)
        for var in ${INPUT_APP_NAMES//${APP_SEPARATOR}/ }
        do          
          APP_FOLDERS=$(find . -maxdepth 1 -name "$var-$APP_VERSION" -type d)
          for APP_FOLDER in $APP_FOLDERS
          do
            TARGET_APP_FOLDERS="${TARGET_APP_FOLDERS}${APP_SEPARATOR}${APP_FOLDER##*/}"
          done
        done
      ;;
    esac
    cd "$DEPLOY_PROJECT_DIR" || exit
  fi
  if [ -n "$TARGET_APP_FOLDERS" ]; then
    TARGET_APP_FOLDERS=${TARGET_APP_FOLDERS:1}
  fi
  echo "$TARGET_APP_FOLDERS"
  return $? 
}

#初始化AppNames
function initAppNames(){
  CALL_FUN_NAME="$1"
  REMIND_INFO="$2"
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【请输入需要${REMIND_INFO}，多个之间请用[$APP_SEPARATOR]隔开。为空表示全部】:" APP_NAMES
  fi
  local TARGET_APP_NAMES
  TARGET_APP_NAMES=$($CALL_FUN_NAME "$APP_NAMES")
  if [ -z "$TARGET_APP_NAMES" ]; then
    if [ -z "$APP_NAMES" ]; then
      echo "未能找到应用名称以[-$APP_VERSION]结尾的部署包。"
    else
      echo "未能找到应用名称为[$APP_NAMES],版本号为[$APP_VERSION]的部署包。"
    fi
    end
  fi
  echo "$TARGET_APP_NAMES"
  return $?
}

#验证操作密码
function validatePassword()
{
  local REMIND_INFO="$1"
  local PASSWORD_VALIDATE_FLAG="0"
  if [ "$CMD_MODE" == "0" ]; then
    local i=1
    while [ $i -le $((APP_OPT_PASSWORD_RETRY_TIMES)) ]
    do
      read -r -p "【$REMIND_INFO,请输入操作密码,输入q退出本次操作】:" OPT_PASSWORD
      if [ "$OPT_PASSWORD" == "q" ]; then
        PASSWORD_VALIDATE_FLAG="2"
        break
      elif [ "$OPT_PASSWORD" == "$APP_OPT_PASSWORD" ]; then
        PASSWORD_VALIDATE_FLAG="1"
        break
      else
        echo "第${i}次输入的密码不正确，请确认。"
      fi
      (( i++ ))
    done
  else
    if [ "$OPT_PASSWORD" == "$APP_OPT_PASSWORD" ]; then
      PASSWORD_VALIDATE_FLAG="1"
    fi
  fi
  if [ "$PASSWORD_VALIDATE_FLAG" != "1" ]; then
    if [ "$PASSWORD_VALIDATE_FLAG" == "2" ]; then
      echo "本次操作主动退出！"
    else
      echo "输入的密码不正确，请确认。本次操作退出！"
    fi
    end
  fi
}

#应用文件列表
function listAppFiles()
{
  if [ ! -d "$DEPLOY_PROJECT_DIR/$ASSEMBLY_FORMAT/$APP_VERSION" ]; then
    echo "目录[$DEPLOY_PROJECT_DIR/$ASSEMBLY_FORMAT/$APP_VERSION]不存在"
    end
  fi
  validatePassword "查看应用文件列表"
  if [ "$ASSEMBLY_FORMAT" == "dir" ]; then
    echo "目录[$DEPLOY_PROJECT_DIR/$ASSEMBLY_FORMAT/$APP_VERSION]中以[-$APP_VERSION]结尾的文件夹列表:"
  else
    echo "目录[$DEPLOY_PROJECT_DIR/$ASSEMBLY_FORMAT/$APP_VERSION]中以[-$APP_VERSION.$ASSEMBLY_FORMAT]结尾的文件列表:"
  fi
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(getAppFiles "")
  if [ -z "$RESULT_APP_NAMES" ]; then
    echo "未能找到符合条件的应用文件列表"
  else
    for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
    do
      echo "$RESULT_APP_NAME" 
    done
  fi
  end  
}

#应用文件夹列表
function listAppFolders(){
  if [ ! -d "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" ]; then
    echo "目录[$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION]不存在"
    end
  fi
  validatePassword "查看应用文件夹列表"
  echo "目录[$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION]中以[-$APP_VERSION]结尾的文件夹列表:"
  local RESULT_APP_FOLDERS=""
  RESULT_APP_FOLDERS=$(getAppFolders "")
  if [ -z "$RESULT_APP_FOLDERS" ]; then
    echo "未能找到符合条件的应用文件夹列表"
  else
    for RESULT_APP_FOLDER in ${RESULT_APP_FOLDERS//${APP_SEPARATOR}/ }
    do
      echo "$RESULT_APP_FOLDER" 
    done
  fi
  end
}

#解压应用
function unzipAppFiles(){
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(initAppNames "getAppFiles" "解压的应用文件列表")
  echo "【待解压的应用文件列表[$RESULT_APP_NAMES]】"
  validatePassword "解压上述应用"
  local BACKUP_TIME
  BACKUP_TIME="$(date +%Y%m%d.%H%M)"
  if [ ! -d "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" ]; then
    mkdir -p "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION"
  fi
  if [ ! -d "$DEPLOY_PROJECT_DIR/$APP_BACKUP_FOLDER/$APP_VERSION" ]; then
    mkdir -p "$DEPLOY_PROJECT_DIR/$APP_BACKUP_FOLDER/$APP_VERSION"
  fi
  cd "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" || exit
  local RESULT_UNZIP_APP_NAMES=""
  for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
  do
    local APP_FOLDER="${RESULT_APP_NAME//.$ASSEMBLY_FORMAT}"
    local CONTINUE_FLAG="0"
    local UNZIP_FLAG="0"
    echo ""
    echo "--------------------应用文件[$RESULT_APP_NAME]:解压--------------------"
    if [ -d "$APP_FOLDER" ]; then
      if [ "$CMD_MODE" == "0" ]; then
        read -r -p "【应用[$APP_FOLDER]已存在，继续则会备份该应用到目录[$DEPLOY_PROJECT_DIR/$APP_BACKUP_FOLDER/$APP_VERSION]下？1-是;其他-否】:" CONTINUE_FLAG
      else
        CONTINUE_FLAG="1"
      fi
      if [ "$CONTINUE_FLAG" == "1" ]; then
        mv "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$APP_FOLDER" "$DEPLOY_PROJECT_DIR/$APP_BACKUP_FOLDER/$APP_VERSION/$APP_FOLDER-bak$BACKUP_TIME"
        echo "备份旧应用[$APP_FOLDER]到目录[$DEPLOY_PROJECT_DIR/$APP_BACKUP_FOLDER/$APP_VERSION],应用的新名称为[$APP_FOLDER-bak$BACKUP_TIME]"
        UNZIP_FLAG="1"
      else
        echo "跳过应用[$APP_FOLDER]"
      fi
    else
      UNZIP_FLAG="1"
    fi
    if [ "$UNZIP_FLAG" == "1" ]; then
      echo "开始解压应用文件[$RESULT_APP_NAME]"
      if [ "$ASSEMBLY_FORMAT" = "zip" ]; then
        unzip -q "$DEPLOY_PROJECT_DIR/$ASSEMBLY_FORMAT/$APP_VERSION/$RESULT_APP_NAME"
      elif [ "$ASSEMBLY_FORMAT" = "tar" ] || [ "$ASSEMBLY_FORMAT" = "tar.gz" ]; then
        tar -zxf "$DEPLOY_PROJECT_DIR/$ASSEMBLY_FORMAT/$APP_VERSION/$RESULT_APP_NAME" -C ./
      elif [ "$ASSEMBLY_FORMAT" = "dir" ]; then
        #加反斜杠 \cp 执行cp命令时不走alias,此时-r参数才有效
        \cp -r "$DEPLOY_PROJECT_DIR/$ASSEMBLY_FORMAT/$APP_VERSION/$RESULT_APP_NAME/$RESULT_APP_NAME" ./
      else
        echo "应用文件[$RESULT_APP_NAME]的文件格式为$ASSEMBLY_FORMAT,暂未实现解压功能"
      fi
      RESULT_UNZIP_APP_NAMES="${RESULT_UNZIP_APP_NAMES}${APP_SEPARATOR}${RESULT_APP_NAME}"
      echo "完成应用文件[$RESULT_APP_NAME]的解压"
    fi
  done
  echo ""
  if [ -n "$RESULT_UNZIP_APP_NAMES" ]; then
    RESULT_UNZIP_APP_NAMES=${RESULT_UNZIP_APP_NAMES:1}
    echo "综述,完成应用文件[$RESULT_UNZIP_APP_NAMES]的解压"
  else
    echo "综述,没有完成应用[$RESULT_APP_NAMES]的解压"
  fi
  cd "$DEPLOY_PROJECT_DIR" || exit
  end
}

#应用赋权
function chmodApp()
{
  if [ ! -d "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" ]; then
    echo "目录[$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION]不存在"
    end
  fi
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(initAppNames "getAppFolders" "赋权的应用名称")
  echo "【待赋权的应用列表[$RESULT_APP_NAMES]】"
  validatePassword "赋权上述应用"
  cd "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" || exit
  local RESULT_CHMOD_APP_NAMES=""
  for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
  do
    echo ""
    echo "--------------------应用[$RESULT_APP_NAME]:赋权--------------------"
    chown -R "$APP_CHOWN_USER_GROUP" "$RESULT_APP_NAME"
    chmod -R 700 "$RESULT_APP_NAME"
    RESULT_CHMOD_APP_NAMES="${RESULT_CHMOD_APP_NAMES}${APP_SEPARATOR}${RESULT_APP_NAME}"
    echo "完成应用[$RESULT_APP_NAME]赋权"
  done
  echo ""
  if [ -n "$RESULT_CHMOD_APP_NAMES" ]; then
    RESULT_CHMOD_APP_NAMES=${RESULT_CHMOD_APP_NAMES:1}
    echo "综述,完成应用[$RESULT_CHMOD_APP_NAMES]的赋权"
  else
    echo "综述,没有完成应用[$RESULT_APP_NAMES]的赋权"
  fi
  cd "$DEPLOY_PROJECT_DIR" || exit
  end
}

#查找应用中的jar包
function searchLibJar()
{
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(initAppNames "getAppFolders" "查找jar包的应用名称")
  echo "【待查找jar包的应用列表[$RESULT_APP_NAMES]】"
  validatePassword "查找上述应用的jar包"
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【请输入查找jar包的关键字】:" SEARCH_JAR_FILE_NAMES
  fi
  cd "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" || exit
  local RESULT_SEARCH_JAR_APP_NAMES=""
  for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
  do
    echo ""
    echo "--------------------应用[$RESULT_APP_NAME]:查找jar包--------------------"
    local RESULT_FLAG="0"
    local JAR_FOLDERS="$RESULT_APP_NAME/$LIB_FOLDER,$RESULT_APP_NAME/WEB-INF/$LIB_FOLDER"
    for JAR_FOLDER in ${JAR_FOLDERS//${APP_SEPARATOR}/ }
    do
      if [ -d "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$JAR_FOLDER" ] ; then
        cd "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$JAR_FOLDER" || exit
        JAR_FILE_NAMES=$(find . -maxdepth 1 -name "${SEARCH_JAR_FILE_NAMES}*" -type f)
        if [ -z "$JAR_FILE_NAMES" ]; then
          echo "未能找到符合条件的jar包"
          continue
        fi
        for JAR_FILE_NAME in $JAR_FILE_NAMES
        do
          echo "${JAR_FILE_NAME##*/}"
        done
        RESULT_FLAG="1"
      fi
    done
    if [ "$RESULT_FLAG" == "1" ]; then
      RESULT_SEARCH_JAR_APP_NAMES="${RESULT_SEARCH_JAR_APP_NAMES}${APP_SEPARATOR}${RESULT_APP_NAME}"
      echo "完成应用[$RESULT_APP_NAME]的jar包查找"
    else
      echo "没有查找到符合条件的jar包"
    fi
  done
  echo ""
  if [ -n "$RESULT_SEARCH_JAR_APP_NAMES" ]; then
    RESULT_SEARCH_JAR_APP_NAMES=${RESULT_SEARCH_JAR_APP_NAMES:1}
    echo "综述,完成应用[$RESULT_SEARCH_JAR_APP_NAMES]的jar包查找"
  else
    echo "综述,没有完成应用[$RESULT_APP_NAMES]的jar包查找"
  fi
  cd "$DEPLOY_PROJECT_DIR" || exit
  end
}

#复制jar包(如隔离网闸驱动)到应用
function copyLibJar()
{
  if [ ! -d "$DEPLOY_PROJECT_DIR/$LIB_FOLDER" ]; then
    echo "jar包根目录[$DEPLOY_PROJECT_DIR/$LIB_FOLDER]不存在."
    end
  fi
  if [ ! -d "$DEPLOY_PROJECT_DIR/$LIB_FOLDER/$LIB_ADD_FOLDER" ]; then
    echo "待添加同步的jar包目录[$DEPLOY_PROJECT_DIR/$LIB_FOLDER/$LIB_ADD_FOLDER]不存在." 
    end
  fi
  cd "$DEPLOY_PROJECT_DIR/$LIB_FOLDER/$LIB_ADD_FOLDER" || exit
  #获取需要添加的同步jar包清单
  local i=0
  local SEARCH_JAR_FILE="*.jar"
  declare -a RESULT_JAR_FILENAMES
  for RESULT_JAR_FILENAME in ./$SEARCH_JAR_FILE
  do
    RESULT_JAR_FILENAMES[$i]=${RESULT_JAR_FILENAME##*/}
    (( i++ ))
  done
  if [ "$i" == "1" ]; then
    if [ "${RESULT_JAR_FILENAMES[0]}" == "$SEARCH_JAR_FILE" ] ; then
      echo "目录[$DEPLOY_PROJECT_DIR/$LIB_FOLDER/$LIB_ADD_FOLDER]不存在待添加同步的jar包."
      end
    fi
  fi  
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(initAppNames "getAppFolders" "拷贝jar包(如隔离网闸驱动)的应用名称")
  echo "【待拷贝jar包的应用列表[$RESULT_APP_NAMES]"
  echo "【待拷贝jar包的列表[${RESULT_JAR_FILENAMES[*]}]"
  validatePassword "拷贝jar包到上述应用"
  cd "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" || exit
  local RESULT_COPY_APP_NAMES=""
  for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
  do
    echo ""
    echo "--------------------应用[$RESULT_APP_NAME]:拷贝jar包--------------------"
    local RESULT_COPY_JAR_FILES=""
    local JAR_FOLDERS="$RESULT_APP_NAME/$LIB_FOLDER,$RESULT_APP_NAME/WEB-INF/$LIB_FOLDER"
    for JAR_FOLDER in ${JAR_FOLDERS//${APP_SEPARATOR}/ }
    do
      if [ ! -d "$JAR_FOLDER" ] ; then
        #echo "目录[$JAR_FOLDER]不存在,无需同步添加的jar包,忽略跳过."
        continue
      fi
      for RESULT_JAR_FILENAME in "${RESULT_JAR_FILENAMES[@]}"
      do
        echo "拷贝jar包[$RESULT_JAR_FILENAME]到应用[$RESULT_APP_NAME]"
        #加反斜杠 \cp 执行cp命令时不走alias,此时-r参数才有效
        \cp -r "$DEPLOY_PROJECT_DIR/$LIB_FOLDER/$LIB_ADD_FOLDER/$RESULT_JAR_FILENAME" "./$JAR_FOLDER/"
        RESULT_COPY_JAR_FILES="${RESULT_COPY_JAR_FILES}${APP_SEPARATOR}${RESULT_JAR_FILENAME}"
      done
    done
    echo ""
    if [ -n "$RESULT_COPY_JAR_FILES" ]; then
      RESULT_COPY_JAR_FILES=${RESULT_COPY_JAR_FILES:1}
      RESULT_COPY_APP_NAMES="${RESULT_COPY_APP_NAMES}${APP_SEPARATOR}${RESULT_APP_NAME}"
      echo "完成jar包[$RESULT_COPY_JAR_FILES]的拷贝."
    else
      echo "目录[$JAR_FOLDERS]不存在，无需同步添加的jar包"
    fi
  done
  echo ""
  if [ -n "$RESULT_COPY_APP_NAMES" ]; then
    RESULT_COPY_APP_NAMES=${RESULT_COPY_APP_NAMES:1}
    echo "综述,完成jar包到应用[$RESULT_COPY_APP_NAMES]的拷贝."
  else
    echo "综述,没有完成jar包到应用[$RESULT_APP_NAMES]的拷贝"
  fi
  cd "$DEPLOY_PROJECT_DIR" || exit
  end
}

#从应用中删除jar包(如隔离网闸驱动)
function delLibJar()
{
  if [ ! -d "$DEPLOY_PROJECT_DIR/$LIB_FOLDER" ]; then
    echo "jar包根目录[$DEPLOY_PROJECT_DIR/$LIB_FOLDER]不存在."
    end
  fi
  if [ ! -d "$DEPLOY_PROJECT_DIR/$LIB_FOLDER/$LIB_DEL_FOLDER" ]; then
    echo "待删除同步的jar包目录[$DEPLOY_PROJECT_DIR/$LIB_FOLDER/$LIB_DEL_FOLDER]不存在." 
    end
  fi
  cd "$DEPLOY_PROJECT_DIR/$LIB_FOLDER/$LIB_DEL_FOLDER" || exit
  #获取需要删除的同步jar包清单
  local i=0
  local SEARCH_JAR_FILE="*.jar"
  declare -a RESULT_JAR_FILENAMES
  for RESULT_JAR_FILENAME in ./$SEARCH_JAR_FILE
  do
    RESULT_JAR_FILENAMES[$i]=${RESULT_JAR_FILENAME##*/}
    (( i++ ))
  done
  if [ "$i" == "1" ]; then
    if [ "${RESULT_JAR_FILENAMES[0]}" == "$SEARCH_JAR_FILE" ] ; then
      echo "目录[$DEPLOY_PROJECT_DIR/$LIB_FOLDER/$LIB_DEL_FOLDER]不存在待删除同步的jar包."
      end
    fi
  fi
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(initAppNames "getAppFolders" "删除jar包(如隔离网闸驱动)的应用名称")
  echo "【待删除jar包的应用列表[$RESULT_APP_NAMES]"
  echo "【待删除jar包的列表[${RESULT_JAR_FILENAMES[*]}]"
  validatePassword "从上述应用中删除jar包"
  cd "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" || exit
  local RESULT_DEL_APP_NAMES=""
  for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
  do
    echo ""
    echo "--------------------应用[$RESULT_APP_NAME]:删除jar包--------------------"
    local RESULT_DEL_JAR_FILES=""
    local JAR_FOLDERS="$RESULT_APP_NAME/$LIB_FOLDER,$RESULT_APP_NAME/WEB-INF/$LIB_FOLDER"
    for JAR_FOLDER in ${JAR_FOLDERS//${APP_SEPARATOR}/ }
    do
      if [ ! -d "$JAR_FOLDER" ]; then
        #echo "应用[$RESULT_APP_NAME]不存在目录[$JAR_FOLDER],无需同步删除jar包,忽略跳过."
        continue
      fi
      for RESULT_JAR_FILENAME in "${RESULT_JAR_FILENAMES[@]}"
      do
        if [ -f "$JAR_FOLDER/$RESULT_JAR_FILENAME" ]; then
          echo "从应用[$RESULT_APP_NAME]中删除jar包[$RESULT_JAR_FILENAME]"
          rm -fr "./$JAR_FOLDER/$RESULT_JAR_FILENAME"
          RESULT_DEL_JAR_FILES="${RESULT_DEL_JAR_FILES}${APP_SEPARATOR}${RESULT_JAR_FILENAME}"
        fi
      done
    done
    echo ""
    if [ -n "$RESULT_DEL_JAR_FILES" ]; then
      RESULT_DEL_JAR_FILES=${RESULT_DEL_JAR_FILES:1}
      RESULT_DEL_APP_NAMES="${RESULT_DEL_APP_NAMES}${APP_SEPARATOR}${RESULT_APP_NAME}"
      echo "完成jar包[$RESULT_DEL_JAR_FILES]的删除"
    else
      echo "目录[${JAR_FOLDERS}]不存在需要同步删除的jar包"
    fi
  done
  echo ""
  if [ -n "$RESULT_DEL_APP_NAMES" ]; then
    RESULT_DEL_APP_NAMES=${RESULT_DEL_APP_NAMES:1}
    echo "综述,完成从应用[$RESULT_DEL_APP_NAMES]删除jar包"
  else
    echo "综述,没有完成[$RESULT_APP_NAMES]的jar包删除"
  fi
  cd "$DEPLOY_PROJECT_DIR" || exit
  end
}

#修改应用中的配置文件bootstrap.yml
function modifyBootStrapYml()
{
  local BOOTSTRAP_FILE="bootstrap.yml"
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(initAppNames "getAppFolders" "修改配置文件[$BOOTSTRAP_FILE]的应用名称")
  echo "【待修改配置文件[$BOOTSTRAP_FILE]的应用列表[$RESULT_APP_NAMES]】"
  validatePassword "修改配置文件[$BOOTSTRAP_FILE]到上述应用"
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【请输入[$BOOTSTRAP_FILE]文件需要替换前的内容】:" BOOTSTRAP_ORIGINAL_CONTENT
    read -r -p "【请输入[$BOOTSTRAP_FILE]文件需要替换后的内容】:" BOOTSTRAP_NEW_CONTENT
  fi
  if [ -z "$BOOTSTRAP_ORIGINAL_CONTENT" ]; then
    echo "替换前的内容为空,请确认."
    end
  fi
  if [ -z "$BOOTSTRAP_NEW_CONTENT" ]; then
    echo "替换后的内容为空,请确认."
    end
  fi
  cd "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" || exit
  local RESULT_MODIFY_APP_NAMES=""
  for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
  do
    echo ""
    echo "--------------------应用[$RESULT_APP_NAME]:修改配置文件$BOOTSTRAP_FILE--------------------"
    local RESULT_MODIFY_BOOTSTRAP_FILES=""
    local BOOTSTRAP_CONF_FOLDERS="$RESULT_APP_NAME/$CONF_FOLDER,$RESULT_APP_NAME/$CONF_FOLDER/config"
    for BOOTSTRAP_CONF_FOLDER in ${BOOTSTRAP_CONF_FOLDERS//${APP_SEPARATOR}/ }
    do
      if [ ! -d "$BOOTSTRAP_CONF_FOLDER" ] ; then
        #echo "应用[$RESULT_APP_NAME]不存在配置文件目录[$BOOTSTRAP_CONF_FOLDER],无需修改配置文件${BOOTSTRAP_FILE}的内容,忽略跳过."
        continue
      fi
      if [ ! -f "$BOOTSTRAP_CONF_FOLDER/$BOOTSTRAP_FILE" ] ; then
        #echo "应用[$RESULT_APP_NAME]的配置文件目录[$BOOTSTRAP_CONF_FOLDER]下不存在配置文件${BOOTSTRAP_FILE},无需修改,忽略跳过."
        continue
      fi
      #MacOS做特殊处理
      if [[ "$(uname -a)" =~ "Darwin" ]]; then
        sed -i "" "s/${BOOTSTRAP_ORIGINAL_CONTENT}/${BOOTSTRAP_NEW_CONTENT}/g" "./$BOOTSTRAP_CONF_FOLDER/$BOOTSTRAP_FILE"
      else
        sed -i "s/${BOOTSTRAP_ORIGINAL_CONTENT}/${BOOTSTRAP_NEW_CONTENT}/g" "./$BOOTSTRAP_CONF_FOLDER/$BOOTSTRAP_FILE"
      fi
      RESULT_MODIFY_BOOTSTRAP_FILES="${RESULT_MODIFY_BOOTSTRAP_FILES}${APP_SEPARATOR}${BOOTSTRAP_FILE}"
    done
    if [ -n "$RESULT_MODIFY_BOOTSTRAP_FILES" ]; then
      RESULT_MODIFY_BOOTSTRAP_FILES=${RESULT_MODIFY_BOOTSTRAP_FILES:1}
      RESULT_MODIFY_APP_NAMES="${RESULT_MODIFY_APP_NAMES}${APP_SEPARATOR}${RESULT_APP_NAME}"
      echo "完成配置文件[$BOOTSTRAP_FILE]的内容替换."
    else
      echo "配置文件[$BOOTSTRAP_FILE]不存在，无需替换内容."
    fi
  done
  echo ""
  if [ -n "$RESULT_MODIFY_APP_NAMES" ]; then
    RESULT_MODIFY_APP_NAMES=${RESULT_MODIFY_APP_NAMES:1}
    echo "综述,完成应用[$RESULT_MODIFY_APP_NAMES]下的配置文件[$BOOTSTRAP_FILE]中的内容替换"
  else
    echo "综述,没有完成应用[$RESULT_APP_NAMES]的配置文件[${BOOTSTRAP_FILE}]中的内容替换"
  fi
  cd "$DEPLOY_PROJECT_DIR" || exit
  end
}

#拷贝bootstray.yml到应用
function copyBootStrapYml()
{
  local BOOTSTRAP_FILE="bootstrap.yml"
  if [ ! -f "$DEPLOY_PROJECT_DIR/$CONF_FOLDER/$BOOTSTRAP_FILE" ]; then
    echo "文件[$DEPLOY_PROJECT_DIR/$CONF_FOLDER/$BOOTSTRAP_FILE]不存在,请项目组自行拷贝."
    end
  fi
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(initAppNames "getAppFolders" "拷贝配置文件${BOOTSTRAP_FILE}的应用名称")
  echo "【待拷贝配置文件[$BOOTSTRAP_FILE]的应用列表[$RESULT_APP_NAMES]】"
  validatePassword "拷贝配置文件[$BOOTSTRAP_FILE]到上述应用"
  cd "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" || exit
  local RESULT_COPY_APP_NAMES=""
  for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
  do
    echo ""
    echo "--------------------应用[$RESULT_APP_NAME]:拷贝配置文件$BOOTSTRAP_FILE--------------------"
    local RESULT_COPY_BOOTSTRAP_FILES=""
    local BOOTSTRAP_CONF_FOLDERS="$RESULT_APP_NAME/$CONF_FOLDER,$RESULT_APP_NAME/$CONF_FOLDER/config"
    for BOOTSTRAP_CONF_FOLDER in ${BOOTSTRAP_CONF_FOLDERS//${APP_SEPARATOR}/ }
    do
      if [ ! -d "$BOOTSTRAP_CONF_FOLDER" ] ; then
        #echo "应用[$RESULT_APP_NAME]不存在目录[$BOOTSTRAP_CONF_FOLDER],无需拷贝配置文件${BOOTSTRAP_FILE},忽略跳过."
        continue
      fi
      if [ ! -f "$BOOTSTRAP_CONF_FOLDER/$BOOTSTRAP_FILE" ] ; then
        #echo "应用[$RESULT_APP_NAME]的目录[$BOOTSTRAP_CONF_FOLDER]下不存在配置文件${BOOTSTRAP_FILE},无需拷贝,忽略跳过."
        continue
      fi
      #加反斜杠 \cp 执行cp命令时不走alias,此时-r参数才有效
      \cp -r "$DEPLOY_PROJECT_DIR/$CONF_FOLDER/$BOOTSTRAP_FILE" "./$BOOTSTRAP_CONF_FOLDER/"
      RESULT_COPY_BOOTSTRAP_FILES="${RESULT_COPY_BOOTSTRAP_FILES}${APP_SEPARATOR}${BOOTSTRAP_FILE}"
    done
    if [ -n "$RESULT_COPY_BOOTSTRAP_FILES" ]; then
      RESULT_COPY_BOOTSTRAP_FILES=${RESULT_COPY_BOOTSTRAP_FILES:1}
      RESULT_COPY_APP_NAMES="${RESULT_COPY_APP_NAMES}${APP_SEPARATOR}${RESULT_APP_NAME}"
      echo "完成配置文件[$BOOTSTRAP_FILE]的拷贝."
    else
      echo "配置文件[$BOOTSTRAP_FILE]不存在，无需拷贝."
    fi
  done
  echo ""
  if [ -n "$RESULT_COPY_APP_NAMES" ]; then
    RESULT_COPY_APP_NAMES=${RESULT_COPY_APP_NAMES:1}
    echo "综述,完成配置文件[${BOOTSTRAP_FILE}]到应用[$RESULT_COPY_APP_NAMES]的拷贝."
  else
    echo "综述,没有完成应用[$RESULT_APP_NAMES]的配置文件[${BOOTSTRAP_FILE}]拷贝"
  fi
  cd "$DEPLOY_PROJECT_DIR" || exit
  end
}

#应用服务启动
function startApp()
{
  checkJdk
  #不允许命令行模式调用
  CMD_MODE="0"
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(initAppNames "getAppFolders" "启动服务的应用名称")
  echo "【待启动服务的应用列表[$RESULT_APP_NAMES]"
  validatePassword "启动上述应用的服务"
  cd "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" || exit
  START_SCRIPTS_NAME="startup.sh"
  local RESULT_START_APP_NAMES=""
  for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
  do
    echo ""
    echo "--------------------应用[$RESULT_APP_NAME]:启动服务--------------------"
    if [ ! -d "$RESULT_APP_NAME/bin" ] || [ ! -f "$RESULT_APP_NAME/bin/$START_SCRIPTS_NAME" ]; then
      echo "应用[$RESULT_APP_NAME]下的bin目录不存在启动脚本[$START_SCRIPTS_NAME],忽略启动."
      continue
    fi
    local START_APP_FLAG="0"
    APP_PID=$(eval "ps -ef|grep \"\-Dbasedir=$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$RESULT_APP_NAME/\"" |grep -v grep|awk '{print $2}')
    if [ -n "$APP_PID" ] ; then
      START_APP_FLAG="1"
    fi
    if [ "$START_APP_FLAG" == "1" ]; then
      echo "应用[$RESULT_APP_NAME]已启动,忽略跳过."
    else
      #启动应用脚本
      nohup "./$RESULT_APP_NAME/bin/$START_SCRIPTS_NAME" >/dev/null 2>&1 &
      #判断应用的java进程是否存在
      local TIMES_TRIED=0
      while [ $TIMES_TRIED -le 10 ]
      do
        (( TIMES_TRIED++ ))
        sleep 2
        echo "第${TIMES_TRIED}次检测应用[$RESULT_APP_NAME]的服务启动状态"
        APP_PID=$(eval "ps -ef|grep \"\-Dbasedir=$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$RESULT_APP_NAME/\"" |grep -v grep|awk '{print $2}')
        if [ -n "$APP_PID" ] ; then
          START_APP_FLAG="1"
          echo "完成应用[$RESULT_APP_NAME]服务的启动"
          break
        fi
      done
    fi
    if [ "$START_APP_FLAG" == "1" ]; then
      RESULT_START_APP_NAMES="${RESULT_START_APP_NAMES}${APP_SEPARATOR}${RESULT_APP_NAME}"
    fi
  done
  echo ""
  if [ -n "$RESULT_START_APP_NAMES" ]; then
    RESULT_START_APP_NAMES=${RESULT_START_APP_NAMES:1}
    echo "综述,完成应用[$RESULT_START_APP_NAMES]的服务启动"
  else
    echo "综述,没有完成应用[$RESULT_APP_NAMES]的服务启动"
  fi
  cd "$DEPLOY_PROJECT_DIR" || exit
  end
}

#应用服务停止
function stopApp()
{
  checkJdk
  #不允许命令行模式调用
  CMD_MODE="0"
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(initAppNames "getAppFolders" "停止服务的应用名称")
  echo "【待停止服务的应用列表[$RESULT_APP_NAMES]"
  validatePassword "停止上述应用的服务"
  cd "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION" || exit
  local RESULT_STOP_APP_NAMES=""
  for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
  do
    echo ""
    echo "--------------------应用[$RESULT_APP_NAME]:停止服务--------------------"
    APP_PID=$(eval "ps -ef|grep \"\-Dbasedir=$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$RESULT_APP_NAME/\"" |grep -v grep|awk '{print $2}')
    if [ -n "$APP_PID" ] ; then
      kill -9 "$APP_PID"
      if [ -f "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$RESULT_APP_NAME/bin/application.pid" ]; then
        rm -fr "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$RESULT_APP_NAME/bin/application.pid"
      fi
      RESULT_STOP_APP_NAMES="${RESULT_STOP_APP_NAMES}${APP_SEPARATOR}${RESULT_APP_NAME}"
      echo "完成应用[$RESULT_APP_NAME]服务的停止"
    else
      echo "应用[$RESULT_APP_NAME]未启动"
    fi
    sleep 2
  done
  echo ""
  if [ -n "$RESULT_STOP_APP_NAMES" ]; then
    RESULT_STOP_APP_NAMES=${RESULT_STOP_APP_NAMES:1}
    echo "综述,完成应用[$RESULT_STOP_APP_NAMES]的服务停止"
  else
    echo "综述,没有完成应用[$RESULT_APP_NAMES]的服务停止"
  fi
  cd "$DEPLOY_PROJECT_DIR" || exit
  end
}

#Docker镜像构建
function buildAppDocker(){
  checkDocker
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(initAppNames "getAppFolders" "构建Docker镜像的应用名称")
  echo "【待构建Docker镜像的应用列表[$RESULT_APP_NAMES]"
  validatePassword "构建上述应用的Docker镜像"
  CURRENT_TIME=$(date +%Y%m%d.%H%M)
  local DOCKER_REPOSITORY_URL=""
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【请输入容器镜像的仓库,为空默认为[$APP_DOCKER_REPOSITORY_URL]】:" DOCKER_REPOSITORY_URL
    read -r -p "【请输入容器镜像的应用命名空间,为空默认为[$APP_DOCKER_REPOSITORY_NAMESPACE]】:" DOCKER_REPOSITORY_NAMESPACE
    if [ "$APP_DOCKER_VERSION_WITH_DATE" == "0" ]; then
      read -r -p "【请输入构建Docker镜像的版本号，为空默认为[$APP_VERSION]】:" DOCKER_BUILD_VERSION
    else
      read -r -p "【请输入构建Docker镜像的版本号，为空默认为[$APP_VERSION-$CURRENT_TIME]】:" DOCKER_BUILD_VERSION
    fi
  fi
  if [ -z "$DOCKER_REPOSITORY_URL" ]; then
    DOCKER_REPOSITORY_URL="$APP_DOCKER_REPOSITORY_URL"
  fi
  if [ -z "$DOCKER_REPOSITORY_NAMESPACE" ]; then
    DOCKER_REPOSITORY_NAMESPACE="$APP_DOCKER_REPOSITORY_NAMESPACE"
  fi
  if [ -z "$DOCKER_BUILD_VERSION" ]; then
    if [ "$APP_DOCKER_VERSION_WITH_DATE" == "0" ]; then
      DOCKER_BUILD_VERSION="$APP_VERSION"
    else
      DOCKER_BUILD_VERSION="$APP_VERSION-$CURRENT_TIME"
    fi
  fi
  local CONFIRM_FLAG="0"
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【确认构建应用列表[$RESULT_APP_NAMES]的Docker镜像吗? 1-是;其他-否】:" CONFIRM_FLAG
  else
    CONFIRM_FLAG="1"
  fi
  if [ "$CONFIRM_FLAG" != "1" ]; then
    end
  fi
  cd "$DEPLOY_PROJECT_DIR/$DOCKERFILE_SCRIPTS_DIRECTORY" || exit
  local RESULT_DOCKER_APP_NAMES=""
  for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
  do
    local DOCKER_IMAGE_NAME=${RESULT_APP_NAME//-${APP_VERSION}}
    echo ""
    echo "--------------------应用文件[$RESULT_APP_NAME]:Docker镜像构建--------------------"
    if [ ! -f "$DOCKERFILE_SCRIPTS_DIRECTORY-$DOCKER_IMAGE_NAME" ]; then
      echo "目录[$DOCKERFILE_SCRIPTS_DIRECTORY]下不存在Dockerfile文件[$DOCKERFILE_SCRIPTS_DIRECTORY-$DOCKER_IMAGE_NAME]!"
      continue
    fi
    if [ ! -d "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$RESULT_APP_NAME" ]; then
      echo "目录[$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION]下不存在待构建镜像的应用[$RESULT_APP_NAME]!"
      continue
    fi
    local SEARCH_DOCKER_IMAGE_INFO=""
    SEARCH_DOCKER_IMAGE_INFO=$(docker images | grep "$DOCKER_REPOSITORY_URL/$DOCKER_REPOSITORY_NAMESPACE/$DOCKER_IMAGE_NAME" | grep "$DOCKER_BUILD_VERSION")
    if [ -n "$SEARCH_DOCKER_IMAGE_INFO" ]; then
      if [ "$APP_DOCKER_OVERWRITE_FLAG" == "0" ]; then
        echo "[REPOSITORY=$DOCKER_REPOSITORY_URL/$DOCKER_REPOSITORY_NAMESPACE/$DOCKER_IMAGE_NAME, TAG=$DOCKER_BUILD_VERSION]的应用镜像已存在,跳过构建."
        continue
      else
        echo "[REPOSITORY=$DOCKER_REPOSITORY_URL/$DOCKER_REPOSITORY_NAMESPACE/$DOCKER_IMAGE_NAME, TAG=$DOCKER_BUILD_VERSION]的应用镜像已存在,将被覆盖."
        #echo "[REPOSITORY=$DOCKER_REPOSITORY_URL/$DOCKER_REPOSITORY_NAMESPACE/$DOCKER_IMAGE_NAME, TAG=$DOCKER_BUILD_VERSION]的应用镜像已存在,开始删除."
        #docker rmi "$DOCKER_REPOSITORY_URL/$DOCKER_REPOSITORY_NAMESPACE/$DOCKER_IMAGE_NAME:$DOCKER_BUILD_VERSION"
        #echo "完成应用镜像[REPOSITORY=$DOCKER_REPOSITORY_URL/$DOCKER_REPOSITORY_NAMESPACE/$DOCKER_IMAGE_NAME, TAG=$DOCKER_BUILD_VERSION]删除."
      fi
    fi
    local DOCKER_BUILD_DIR="$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$RESULT_APP_NAME"
    #带tomcat中间件的应用在docker构建时，设置构建目录为webapps下的应用部署包目录
    if [ -d "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$RESULT_APP_NAME/bin" ] && [ -d "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$RESULT_APP_NAME/webapps" ] && [ -d "$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$RESULT_APP_NAME/webapps/$DOCKER_IMAGE_NAME" ]; then
      DOCKER_BUILD_DIR="$DEPLOY_PROJECT_DIR/$APP_UNZIP_FOLDER/$APP_VERSION/$RESULT_APP_NAME/webapps/$DOCKER_IMAGE_NAME"
      #带tomcat中间件的应用创建福建配置目录，防止构建docker时失败
      mkdir -p "$DEPLOY_PROJECT_DIR/$DOCKERFILE_SCRIPTS_DIRECTORY/$DOCKERFILE_CONF_DIRECTORY/$DOCKER_IMAGE_NAME"
    fi
    if [ -d "$DEPLOY_PROJECT_DIR/$DOCKERFILE_SCRIPTS_DIRECTORY/$DOCKERFILE_CONF_DIRECTORY/$DOCKER_IMAGE_NAME" ]; then
      cd "$DOCKERFILE_CONF_DIRECTORY" || exit
      echo "复制Docker镜像应用[$DOCKER_IMAGE_NAME]的附加配置目录[$DOCKER_IMAGE_NAME-$DOCKERFILE_CONF_DIRECTORY]"
      \cp -r "$DOCKER_IMAGE_NAME" "$DOCKER_BUILD_DIR/$DOCKER_IMAGE_NAME-$DOCKERFILE_CONF_DIRECTORY"
      echo "完成拷贝Docker镜像应用[$DOCKER_IMAGE_NAME]的附加配置目录"
      cd ..
    fi
    echo "开始构建Docker镜像应用[$DOCKER_IMAGE_NAME]"
    set -x
    docker build --build-arg APP_BUILD_VERSION="$APP_VERSION" --build-arg APP_BUILD_TIME="$CURRENT_TIME" -f "$DOCKERFILE_SCRIPTS_DIRECTORY-$DOCKER_IMAGE_NAME" -t "$DOCKER_REPOSITORY_URL/$DOCKER_REPOSITORY_NAMESPACE/$DOCKER_IMAGE_NAME:$DOCKER_BUILD_VERSION" "$DOCKER_BUILD_DIR"
    set +x
    echo "完成构建Docker镜像应用[$DOCKER_IMAGE_NAME]"
    if [ -d "$DOCKER_BUILD_DIR/$DOCKER_IMAGE_NAME-$DOCKERFILE_CONF_DIRECTORY" ]; then
      echo "开始删除Docker镜像应用[$DOCKER_IMAGE_NAME]的附加配置目录[$DOCKER_IMAGE_NAME-$DOCKERFILE_CONF_DIRECTORY]"
      rm -fr "$DOCKER_BUILD_DIR/$DOCKER_IMAGE_NAME-$DOCKERFILE_CONF_DIRECTORY"
      echo "完成删除Docker镜像应用[$DOCKER_IMAGE_NAME]的附加配置目录[$DOCKER_IMAGE_NAME-$DOCKERFILE_CONF_DIRECTORY]"
    fi
    RESULT_DOCKER_APP_NAMES="${RESULT_DOCKER_APP_NAMES}${APP_SEPARATOR}${RESULT_APP_NAME}"
  done
  echo ""
  if [ -n "$RESULT_DOCKER_APP_NAMES" ]; then
    RESULT_DOCKER_APP_NAMES=${RESULT_DOCKER_APP_NAMES:1}
    echo "综述,完成应用[$RESULT_DOCKER_APP_NAMES]的Docker镜像构建"
  else
    echo "综述,没有完成应用[$RESULT_APP_NAMES]的Docker镜像构建"
  fi
  cd "$DEPLOY_PROJECT_DIR" || exit
  end
}

#Docker镜像推送
function pushAppDocker()
{
  checkDocker
  local RESULT_APP_NAMES=""
  RESULT_APP_NAMES=$(initAppNames "getAppFolders" "推送Docker镜像的应用名称")
  echo "【待推送Docker镜像的应用列表[$RESULT_APP_NAMES]"
  validatePassword "推送上述应用的Docker镜像"
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【请输入容器镜像的仓库,为空默认为[$APP_DOCKER_REPOSITORY_URL]】:" DOCKER_REPOSITORY_URL
    read -r -p "【请输入容器镜像的应用命名空间,为空默认为[$APP_DOCKER_REPOSITORY_NAMESPACE]】:" DOCKER_REPOSITORY_NAMESPACE
    if [ "$APP_DOCKER_VERSION_WITH_DATE" == "0" ]; then
      read -r -p "【请输入构建Docker镜像的版本号，为空默认为[$APP_VERSION]】:" DOCKER_BUILD_VERSION
    else
      read -r -p "【请输入构建Docker镜像的版本号，为空默认为[$APP_VERSION-$CURRENT_TIME]】:" DOCKER_BUILD_VERSION
    fi
  fi
  if [ -z "$DOCKER_REPOSITORY_URL" ]; then
    DOCKER_REPOSITORY_URL="$APP_DOCKER_REPOSITORY_URL"
  fi
  if [ -z "$DOCKER_REPOSITORY_NAMESPACE" ]; then
    DOCKER_REPOSITORY_NAMESPACE="$APP_DOCKER_REPOSITORY_NAMESPACE"
  fi
  if [ -z "$DOCKER_BUILD_VERSION" ]; then
    if [ "$APP_DOCKER_VERSION_WITH_DATE" == "0" ]; then
      DOCKER_BUILD_VERSION="$APP_VERSION"
    else
      DOCKER_BUILD_VERSION="$APP_VERSION-$CURRENT_TIME"
    fi
  fi
  echo ""
  echo "【推送镜像前请确保已成功登录Docker镜像仓库[$DOCKER_REPOSITORY_URL]"
  echo ""
  local CONFIRM_FLAG="0"
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【确认需要推送应用列表[$RESULT_APP_NAMES]的Docker镜像吗? 1-是;其他-否】:" CONFIRM_FLAG
  else
    CONFIRM_FLAG="1"
  fi
  if [ "$CONFIRM_FLAG" != "1" ]; then
    end
  fi
  local RESULT_DOCKER_APP_NAMES=""
  for RESULT_APP_NAME in ${RESULT_APP_NAMES//${APP_SEPARATOR}/ }
  do
    local DOCKER_IMAGE_NAME="${RESULT_APP_NAME//-${APP_VERSION}}"
    local SEARCH_DOCKER_IMAGE_INFO=""
    echo ""
    echo "--------------------应用文件[$RESULT_APP_NAME]:Docker镜像推送--------------------"
    local SEARCH_DOCKER_IMAGE_INFO=""
    SEARCH_DOCKER_IMAGE_INFO=$(docker images | grep "$DOCKER_REPOSITORY_URL/$DOCKER_REPOSITORY_NAMESPACE/$DOCKER_IMAGE_NAME" | grep "$DOCKER_BUILD_VERSION")
    if [ -n "$SEARCH_DOCKER_IMAGE_INFO" ]; then
      #push镜像到镜像仓库
      set -x
      docker push "$DOCKER_REPOSITORY_URL/$DOCKER_REPOSITORY_NAMESPACE/$DOCKER_IMAGE_NAME:$DOCKER_BUILD_VERSION"
      set +x
      RESULT_DOCKER_APP_NAMES="${RESULT_DOCKER_APP_NAMES}${APP_SEPARATOR}${DOCKER_IMAGE_NAME}"
      echo "完成[REPOSITORY=$DOCKER_REPOSITORY_URL/$DOCKER_REPOSITORY_NAMESPACE/$DOCKER_IMAGE_NAME, TAG=$DOCKER_BUILD_VERSION]的应用Docker镜像推送"
    else
      echo "未能找到[REPOSITORY=$DOCKER_REPOSITORY_URL/$DOCKER_REPOSITORY_NAMESPACE/$DOCKER_IMAGE_NAME, TAG=$DOCKER_BUILD_VERSION]的应用Docker镜像"
    fi
  done
  echo ""
  if [ -n "$RESULT_DOCKER_APP_NAMES" ]; then
    RESULT_DOCKER_APP_NAMES=${RESULT_DOCKER_APP_NAMES:1}
    echo "综述,完成镜像名称为[$RESULT_DOCKER_APP_NAMES],版本号为[$DOCKER_BUILD_VERSION]的Docker镜像推送"
  else
    echo "综述,没有完成镜像名称为[$RESULT_APP_NAMES],版本号为[$DOCKER_BUILD_VERSION]的Docker镜像推送"
  fi
  end
}

#登录Docker仓库
function loginAppDocker()
{
  checkDocker
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【请输入容器镜像仓库的地址,为空默认为[$APP_DOCKER_REPOSITORY_URL]】:" DOCKER_REPOSITORY_URL
    read -r -p "【请输入容器镜像仓库的用户名,为空默认为[$APP_DOCKER_REPOSITORY_USERNAME]】:" DOCKER_REPOSITORY_USERNAME
    read -r -p "【请输入容器镜像仓库的密码】:" DOCKER_REPOSITORY_PASSWORD
  fi
  if [ -z "$DOCKER_REPOSITORY_URL" ]; then
    DOCKER_REPOSITORY_URL="$APP_DOCKER_REPOSITORY_URL"
  fi
  if [ -z "$DOCKER_REPOSITORY_USERNAME" ]; then
    DOCKER_REPOSITORY_USERNAME="$APP_DOCKER_REPOSITORY_USERNAME"
  fi
  echo ""
  echo "--------------------登录Docker镜像仓库:${DOCKER_REPOSITORY_URL} --------------------"
  if [ -z "$DOCKER_REPOSITORY_PASSWORD" ]; then
    echo "容器镜像仓库的密码不能为空"
  else
    #登录docker镜像仓库
    local DOCKER_LOGIN_INFO=""
    DOCKER_LOGIN_INFO=$(docker login -u "$DOCKER_REPOSITORY_USERNAME" -p "$DOCKER_REPOSITORY_PASSWORD" "$DOCKER_REPOSITORY_URL")
    if [ "$DOCKER_LOGIN_INFO" == "Login Succeeded" ]; then
      echo "看到提示消息【 ${DOCKER_LOGIN_INFO} 】，说明登录Docker镜像仓库[$DOCKER_REPOSITORY_URL]成功了."
    else
      echo "登录Docker镜像仓库[$DOCKER_REPOSITORY_URL]失败."
    fi
  fi
  end
}

#登出Docker仓库
function logoutAppDocker()
{
  checkDocker
  validatePassword "登出上述的Docker镜像仓库"
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【请输入容器镜像仓库的地址,为空默认为[$APP_DOCKER_REPOSITORY_URL]】:" DOCKER_REPOSITORY_URL
  fi
  if [ -z "$DOCKER_REPOSITORY_URL" ]; then
    DOCKER_REPOSITORY_URL="$APP_DOCKER_REPOSITORY_URL"
  fi
  echo ""
  echo "--------------------登出Docker镜像仓库:${DOCKER_REPOSITORY_URL} --------------------"
  #登出docker镜像仓库
  local DOCKER_LOGOUT_INFO=""
  DOCKER_LOGOUT_INFO=$(docker logout "$DOCKER_REPOSITORY_URL")
  if [ "$DOCKER_LOGOUT_INFO" == "Removing login credentials for ${DOCKER_REPOSITORY_URL}" ]; then
    echo "看到提示消息【 Removing login credentials for ${DOCKER_REPOSITORY_URL} 】,说明已成功登出Docker镜像仓库[$DOCKER_REPOSITORY_URL]了."  
  else
    echo "登出Docker镜像仓库[$DOCKER_REPOSITORY_URL]失败."
  fi 
  end
}

#设置构建参数
function setBuildParam()
{
  #不允许命令行模式调用
  CMD_MODE="0"
  echo "【设置构建参数】"
  validatePassword "设置构建参数"
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【请输入容器镜像的仓库,为空默认为[$APP_DOCKER_REPOSITORY_URL]】:" INPUT_DOCKER_REPOSITORY_URL
    read -r -p "【请输入容器镜像的应用命名空间,为空默认为[$APP_DOCKER_REPOSITORY_NAMESPACE]】:" INPUT_DOCKER_REPOSITORY_NAMESPACE 
    read -r -p "【请输入应用版本号,为空默认为[$APP_VERSION]】:" INPUT_APP_VERSION
    read -r -p "【请输入应用打包文件格式,为空默认为默认[$ASSEMBLY_FORMAT]】:" INPUT_ASSEMBLY_FORMAT
    read -r -p "【请输入操作新密码,为空则不修改】:" INPUT_APP_OPT_PASSWORD
    read -r -p "【请再次输入操作新密码,为空则不修改】:" INPUT_APP_OPT_CONFIRM_PASSWORD
  fi
  if [ -n "$INPUT_DOCKER_REPOSITORY_URL" ]; then
    APP_DOCKER_REPOSITORY_URL="$INPUT_DOCKER_REPOSITORY_URL"
  fi
  if [ -n "$INPUT_DOCKER_REPOSITORY_NAMESPACE" ]; then
    APP_DOCKER_REPOSITORY_NAMESPACE="$INPUT_DOCKER_REPOSITORY_NAMESPACE"
  fi
  if [ -n "$INPUT_APP_VERSION" ]; then
    APP_VERSION="$INPUT_APP_VERSION"
  fi
  if [ "$INPUT_ASSEMBLY_FORMAT" != "tar" ] && [ "$INPUT_ASSEMBLY_FORMAT" != "tar.gz" ] && [ "$INPUT_ASSEMBLY_FORMAT" != "dir" ]; then
    INPUT_ASSEMBLY_FORMAT="$ASSEMBLY_FORMAT"
  fi
  ASSEMBLY_FORMAT="$INPUT_ASSEMBLY_FORMAT"
  if [ -n "$INPUT_APP_OPT_PASSWORD" ] && [ "$INPUT_APP_OPT_PASSWORD" == "$INPUT_APP_OPT_CONFIRM_PASSWORD" ];then
    APP_OPT_PASSWORD=$INPUT_APP_OPT_PASSWORD
    echo "设置操作密码成功"
  fi
  displaySettingParam
}

#显示构建参数
function displaySettingParam(){
  echo "[$APP_ID] 主目录:$DEPLOY_PROJECT_DIR"
  echo "[$APP_ID] 容器镜像的仓库地址:$APP_DOCKER_REPOSITORY_URL"
  echo "[$APP_ID] 容器镜像的应用命名空间:$APP_DOCKER_REPOSITORY_NAMESPACE"
  echo "[$APP_ID] 应用版本号:$APP_VERSION"
  echo "[$APP_ID] 应用打包文件格式:$ASSEMBLY_FORMAT"
  echo "[$APP_ID] Dockerfile构建脚本目录:$DOCKERFILE_SCRIPTS_DIRECTORY"
  echo "[$APP_ID] Dockerfile配置文件目录:$DOCKERFILE_CONF_DIRECTORY"
  echo "[$APP_ID] 应用解压根目录:$APP_UNZIP_FOLDER"
  echo "[$APP_ID] 应用备份根目录:$APP_BACKUP_FOLDER"
  end
}

function help()
{
  echo ""
  echo "-------------------------------------------------【功能参数说明】-------------------------------------------------"
  echo "$  -f:功能代码                                                        -p:操作密码                                $"
  echo "$                                                                                                                $"
  echo "$  -v:应用版本                                                                                                   $"
  echo "$  -a:应用打包格式                                                                                               $"
  echo "$  -m:应用名称(例如: csp-admin)                                                                                  $"
  echo "$  -k:jar包搜索关键字                                                                                            $"
  echo "$  -o:bootstrap.yml替换前的内容                                       -n:bootstrap.yml替换后的内容               $"
  echo "$                                                                                                                $"
  echo "$  -R:容器镜像仓库地址                                                -N:容器镜像仓库命名空间                    $"
  echo "$  -U:容器镜像仓库用户名                                              -P:容器镜像仓库密码                        $"
  echo "$  -V:Docker镜像版本                                                                                             $"
  echo "$                                                                                                                $"
  echo "-------------------------------------------------【功能命令行调用】-----------------------------------------------"
  echo "11.应用文件列表        : sh $SCRIPT_FILE_NAME -f \"11\" -p \"操作密码\" -v \"版本号\" -a \"应用打包格式\""  
  echo "12.应用文件夹列表      : sh $SCRIPT_FILE_NAME -f \"12\" -p \"操作密码\" -v \"版本号\""
  echo "13.解压应用            : sh $SCRIPT_FILE_NAME -f \"13\" -p \"操作密码\" -v \"版本号\" -a \"应用打包格式\" -m \"应用名称\""
  echo "21.应用赋权            : sh $SCRIPT_FILE_NAME -f \"21\" -p \"操作密码\" -v \"版本号\" -m \"应用名称\""
  echo "22.查找应用中的jar包   : sh $SCRIPT_FILE_NAME -f \"22\" -p \"操作密码\" -v \"版本号\" -m \"应用名称\" -k \"jar包搜索关键字\""
  echo "23.复制jar包到应用     : sh $SCRIPT_FILE_NAME -f \"23\" -p \"操作密码\" -v \"版本号\" -m \"应用名称\""
  echo "24.从应用中删除jar包   : sh $SCRIPT_FILE_NAME -f \"24\" -p \"操作密码\" -v \"版本号\" -m \"应用名称\""
  echo "25.修改bootstrap.yml   : sh $SCRIPT_FILE_NAME -f \"25\" -p \"操作密码\" -v \"版本号\" -m \"应用名称\" -o \"替换前的内容\" -n \"替换后的内容\""
  echo "26.拷贝bootstrap.yml   : sh $SCRIPT_FILE_NAME -f \"26\" -p \"操作密码\" -v \"版本号\" -m \"应用名称\""
  #echo "31.应用服务启动        : sh $SCRIPT_FILE_NAME -f \"31\" -p \"操作密码\" -v \"版本号\" -m \"应用名称\""
  #echo "32.应用服务停止        : sh $SCRIPT_FILE_NAME -f \"32\" -p \"操作密码\" -v \"版本号\" -m \"应用名称\""
  echo "41.构建Docker镜像      : sh $SCRIPT_FILE_NAME -f \"41\" -p \"操作密码\" -v \"版本号\" -m \"应用名称\" -R \"容器镜像仓库地址\" -N \"容器镜像仓库命名空间\" -V \"Docker镜像版本号\""
  echo "42.推送Docker镜像      : sh $SCRIPT_FILE_NAME -f \"42\" -p \"操作密码\" -v \"版本号\" -m \"应用名称\" -R \"容器镜像仓库地址\" -N \"容器镜像仓库命名空间\" -V \"Docker镜像版本号\""
  echo "43.登录Docker仓库      : sh $SCRIPT_FILE_NAME -f \"43\" -R \"容器镜像仓库地址\" -U \"容器镜像仓库用户名\" -P \"容器镜像仓库密码\""
  echo "44.登出Docker仓库      : sh $SCRIPT_FILE_NAME -f \"44\" -p \"操作密码\" -R \"容器镜像仓库地址\""
  echo " 0.帮助(help)          : sh $SCRIPT_FILE_NAME -f \"0\""
  end
}

function end(){
  if [ "$CMD_MODE" == "0" ]; then
    echo ""
    echo "请按任意键继续..."
    char=$(get_char)
    echo "$char"
    init
  else
    if [ "$CMD_MODE" == "1" ]; then
      exit 0
    fi
  fi
}

function get_char()
{
  SAVEDSTTY=$(stty -g)
  stty -echo
  stty cbreak
  dd if=/dev/tty bs=1 count=1 2> /dev/null
  stty -raw
  stty echo
  stty "$SAVEDSTTY"
}

function init()
{
  clear
  echo "=============================================================================="
  echo "$                                                                            $"
  echo "$                   基于统一开发平台CSP的业务系统部署工具                    $"
  echo "$                                                                            $"
  echo "$                         YiRong All Right Reserved                          $"
  echo "$                           Copyright 2002 - 现在                            $"
  echo "$                                                                            $"
  echo "$        -----------------------【应用清单】-------------------------        $"
  echo "$        $       11.应用文件列表            12.应用文件夹列表       $        $"
  echo "$        $       13.解压应用                                        $        $"
  echo "$                                                                            $"
  echo "$        -----------------------【应用准备】-------------------------        $"
  echo "$        $       21.应用赋权                22.查找应用中的jar包    $        $"
  echo "$        $       23.复制jar包到应用         24.从应用中删除jar包    $        $"
  echo "$        $       25.修改bootstrap.yml       26.拷贝bootstrap.yml    $        $"
  echo "$                                                                            $"
  echo "$        -----------------------【应用服务操作】---------------------        $"
  echo "$        $       31.应用服务启动            32.应用服务停止                  $"
  echo "$                                                                            $"
  echo "$        -----------------------【Docker构建上云】-------------------        $"
  echo "$        $       41.构建Docker镜像          42.推送Docker镜像       $        $"
  echo "$        $       43.登录Docker仓库          44.登出Docker仓库       $        $"
  echo "$                                                                            $"
  echo "$        -----------------------【其他】-----------------------------        $"
  echo "$        $       91.设置构建参数            92.显示构建参数         $        $"
  echo "$        $       98.清除(clear)             99.退出(quit/exit)      $        $"
  echo "$        $        0.帮助(help)                                      $        $"
  echo "$                                                                            $"
  echo "=============================================================================="
  #选择功能
  n=""
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【请选择】:" n
  else
    n="$FUNCTION_CODE"
  fi
  echo ""
  echo "    当前路径:$DEPLOY_PROJECT_DIR,输入的功能代码[$n]"
  echo "容器镜像仓库:$APP_DOCKER_REPOSITORY_URL      命名空间:$APP_DOCKER_REPOSITORY_NAMESPACE"
  echo "  应用版本号:$APP_VERSION      应用打包文件格式:$ASSEMBLY_FORMAT      应用分隔符:$APP_SEPARATOR"
  echo "  应用版本号:$APP_VERSION"
  echo "  应用版本号:$APP_VERSION"
  echo "请确认以上环境变量【容器镜像服务-命名空间】、【应用版本号】是否正确，若不正确可手工修改环境脚本[$CONF_FOLDER/$INI_FILE]中的变量。"
  echo ""
  case $n in
    "11")
      listAppFiles        
    ;;
    "12")
      listAppFolders
    ;;
    "13")
      unzipAppFiles
    ;;
    "21")
      chmodApp
    ;;
    "22")
      searchLibJar
    ;;
    "23")
      copyLibJar
    ;;
    "24")
      delLibJar
    ;;
    "25")
      modifyBootStrapYml
    ;;
    "26")
      copyBootStrapYml
    ;;
    "31")
      startApp
    ;;
    "32")
      stopApp
    ;;
    "41")
      buildAppDocker
    ;;
    "42")
      pushAppDocker
    ;;
    "43")
      loginAppDocker
    ;;
    "44")
      logoutAppDocker
    ;;
    "91")
      setBuildParam
    ;;
    "92")
      displaySettingParam
    ;;
    "98")
      clear&&init
    ;;
    "99")
      echo "退出"
      echo ""
      echo ""
      exit
    ;;
    "0")
      help
    ;;
    *)
      echo "输入有误，请重新选择"
      end
    ;;
  esac
}

init
