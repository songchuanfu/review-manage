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

# 设置项目的构建工程路径
BUILD_PROJECT_DIR=$(dirname "$PRG")

# make it fully qualified
cd "${BUILD_PROJECT_DIR}" || exit
BUILD_PROJECT_DIR=$(pwd)

# 脚本文件名称
SCRIPT_FILE_NAME="build.sh"

#是否清理构建:1-是,0-否
CLEAN_FLAG="1"

#函数功能代码
FUNCTION_CODE=""

#子工程名称
MODULE_NAME=""

#微服务可清空主路径工程
MAIN_PROJECT_DIR=""

#是否启用资源目录过滤:1-是,0-否
RESOURCE_FILTER_FLAG="1"

#设置构建的版本号
RELEASE_VERSION=""

while getopts ":f:m:v:" opt
do
  case $opt in
    f)
      FUNCTION_CODE="$OPTARG"
    ;;
    m)
      MODULE_NAME="$OPTARG"
    ;;
    v)
      RELEASE_VERSION="$OPTARG"
    ;;
    ?)
      echo "opt:$opt"
      echo "Unknown parameter"
      exit 1
    ;;
  esac
done

function init()
{
  clear
  if [ -z "$FUNCTION_CODE" ]; then
    echo "功能代码为空，请通过参数-f传入"
    exit 1
  fi
  case $FUNCTION_CODE in
    11) # 11.修改pom版本号
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}" -l "${MAIN_PROJECT_DIR}" -v "${RELEASE_VERSION}"
    ;;
    21) # 21.清理项目
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}" -l "${MAIN_PROJECT_DIR}"
    ;;
    22|23|24|25) # 22.打包、23.打包(BootJar)、24.打包(BootJar全分离)、25.打包(Common Jar)
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}" -l "${MAIN_PROJECT_DIR}" -m "${MODULE_NAME}" -c "${CLEAN_FLAG}" -r "${RESOURCE_FILTER_FLAG}"
    ;;
    26) # 26.生成Dockerfile
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}" -l "${MAIN_PROJECT_DIR}" -m "${MODULE_NAME}" -c "${CLEAN_FLAG}"
    ;;
    31|32) # 31.安装到本地仓库、32.部署到Nexus私服
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}" -l "${MAIN_PROJECT_DIR}" -m "${MODULE_NAME}" -c "${CLEAN_FLAG}"
    ;;
    33) # 33.发布部署包到Nexus私服
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}" -l "${MAIN_PROJECT_DIR}" -m "${MODULE_NAME}" -v "${RELEASE_VERSION}"
    ;;
    34|35|36) # 34.发布父pom到Nexus私服、35.安装父pom到本地仓库、36.安装并发布父pom到仓库
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}" -l "${MAIN_PROJECT_DIR}" -v "${RELEASE_VERSION}" -c "${CLEAN_FLAG}"
    ;;
    41) # 41.git更新代码
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}" -l "${MAIN_PROJECT_DIR}"
    ;;
    42) # 42.git生成标签
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}" -l "${MAIN_PROJECT_DIR}" -v "${RELEASE_VERSION}"
    ;;
    43) # 43.git提交pom.xml
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}" -l "${MAIN_PROJECT_DIR}" -v "${RELEASE_VERSION}"
    ;;
    44) # 44.git代码发布
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}" -l "${MAIN_PROJECT_DIR}" -v "${RELEASE_VERSION}"
    ;;
    0) # 0.帮助(help)
      sh ${SCRIPT_FILE_NAME} -f "${FUNCTION_CODE}"
    ;;
    *)
      echo "输入有误，请重新选择"
    ;;
  esac
}

init
