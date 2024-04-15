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
cd "$BUILD_PROJECT_DIR" || exit
BUILD_PROJECT_DIR="$(pwd)"

# 脚本文件名称
SCRIPT_FILE_NAME="build.sh"

# nexus的默认配置信息
DEFAULT_NEXUS_URL="http://27.196.141.121:18081"
DEFAULT_NEXUS_USERNAME="yirong-deploy"
DEFAULT_NEXUS_PASSWORD="P@ssw0rd#yr"

#应用的前缀
APP_ID="csp"

# 设置项目部署包打包输出目录
ASSEMBLY_OUTPUT_DIRECTORY="$BUILD_PROJECT_DIR/target/$APP_ID"

# url地址带中文需要urlencode，"二进制发布包"URL编码
NEXUS_ORIGINAL_UPLOAD_URL="repository/resources/$APP_ID/二进制发布包"
NEXUS_UPLOAD_URL="repository/resources/$APP_ID/%E4%BA%8C%E8%BF%9B%E5%88%B6%E5%8F%91%E5%B8%83%E5%8C%85"

# 打包文件格式(支持zip、tar、tar.gz、dir等),默认设置为zip
ASSEMBLY_FORMAT="zip"

#设置构建工具为maven
BUILD_TOOL="maven"

#是否命令行模式调用
CMD_MODE="0"

#设置部署类型，dev-开发;test-测试;prod-生产
DEPLOY_TYPE="prod"

# snapshots包强制更新,默认为空表示不强制更新快照包
MAVEN_SNAPSHOTS=""

# 离线执行命令,默认为空表示不采用离线执行命令
MAVEN_OFFLINE=""

#是否清理构建:1-是,0-否
CLEAN_FLAG="1"

#函数功能代码
FUNCTION_CODE=""

#子工程名称
MODULE_NAME=""

#根工程的目录
ROOT_PROJECT_DIR=""

#根工程的名称
ROOT_PROJECT_NAME=""

#主工程的目录
MAIN_PROJECT_DIR=""

#是否启用资源目录过滤:1-是,0-否
RESOURCE_FILTER_FLAG="1"

#设置构建的版本号
RELEASE_VERSION=""

#上传部署包到nexus的参数配置
NEXUS_URL=""
NEXUS_USERNAME=""
NEXUS_PASSWORD=""

while getopts ":a:b:c:d:f:l:m:n:o:p:r:s:u:v:" opt
do
  case $opt in
    a)
      ASSEMBLY_FORMAT="$OPTARG"
    ;;
    b)
      BUILD_TOOL="$OPTARG"
    ;;
    c)
      CLEAN_FLAG="$OPTARG"
    ;;
    d)
      DEPLOY_TYPE="$OPTARG"
    ;;
    f)
      FUNCTION_CODE="$OPTARG"
    ;;
    l)
      MAIN_PROJECT_DIR="$OPTARG"
    ;;      
    m)
      MODULE_NAME="$OPTARG"
    ;;
    n)
      NEXUS_URL="$OPTARG"
    ;;
    o)
      MAVEN_OFFLINE="$OPTARG"
    ;;
    p)
      NEXUS_PASSWORD="$OPTARG"
    ;;
    r)
      RESOURCE_FILTER_FLAG="$OPTARG"
    ;;
    s)
      MAVEN_SNAPSHOTS="$OPTARG"
    ;;       
    u)
      NEXUS_USERNAME="$OPTARG"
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

if [ "$ASSEMBLY_FORMAT" != "tar" ] && [ "$ASSEMBLY_FORMAT" != "tar.gz" ] && [ "$ASSEMBLY_FORMAT" != "dir" ]; then
  ASSEMBLY_FORMAT="zip"
fi
if [ "$BUILD_TOOL" != "gradle" ]; then
  BUILD_TOOL="maven"
fi
if [ "$DEPLOY_TYPE" != "dev" ] && [ "$DEPLOY_TYPE" != "test" ]; then
  DEPLOY_TYPE="prod"
fi
if [ "$MAVEN_SNAPSHOTS" == "1" ];then
  MAVEN_SNAPSHOTS="-U"
else
  MAVEN_SNAPSHOTS=""
fi
if [ "$MAVEN_OFFLINE" == "1" ];then
  MAVEN_OFFLINE="-o"
else
  MAVEN_OFFLINE=""
fi

if [ "$CLEAN_FLAG" != "0" ]; then
  CLEAN_FLAG="1"
fi
if [ "$RESOURCE_FILTER_FLAG" != "0" ]; then
  RESOURCE_FILTER_FLAG="1"
fi
if [ -n "$FUNCTION_CODE" ]; then
  CMD_MODE="1"
fi

if [ -z "$NEXUS_URL" ]; then
  NEXUS_URL="$DEFAULT_NEXUS_URL"
fi
if [ -z "$NEXUS_USERNAME" ]; then
  NEXUS_USERNAME="$DEFAULT_NEXUS_USERNAME"
fi
if [ -z "$NEXUS_PASSWORD" ]; then
  NEXUS_PASSWORD="$DEFAULT_NEXUS_PASSWORD"
fi

function initMainProjectDir()
{
  #主工程路径为空，则查找父级以-parent结尾的目录，主要适用于微服务
  if [ -z "$MAIN_PROJECT_DIR" ]; then
    cd "$BUILD_PROJECT_DIR/.." || exit
    #local SEARCH_PARENT_PROJECT_NAME PARENT_PROJECT_NAMES
    #SEARCH_PARENT_PROJECT_NAME="*-parent"
    # 设置父项目工程名称
    local PARENT_PROJECT_NAMES RESULT_PARENT_PROJECT_NAME RESULT_PARENT_PROJECT_NUM
    RESULT_PARENT_PROJECT_NAME=""
    RESULT_PARENT_PROJECT_NUM="0"
    PARENT_PROJECT_NAMES=$(find . -maxdepth 1 -name "*-parent" -type d)
    for PARENT_PROJECT_NAME in $PARENT_PROJECT_NAMES
    do
      if [ -d "$PARENT_PROJECT_NAME" ] && [ -f "$PARENT_PROJECT_NAME/pom.xml" ]; then
        RESULT_PARENT_PROJECT_NAME="${PARENT_PROJECT_NAME##*/}"
        RESULT_PARENT_PROJECT_NUM=$((RESULT_PARENT_PROJECT_NUM+1))
      fi
    done
    if [ "$RESULT_PARENT_PROJECT_NUM" == "1" ]; then
      MAIN_PROJECT_DIR="$(pwd)/$RESULT_PARENT_PROJECT_NAME"
      APP_ID="${RESULT_PARENT_PROJECT_NAME%-*}"
      ASSEMBLY_OUTPUT_DIRECTORY="$BUILD_PROJECT_DIR/target/$APP_ID"
      NEXUS_ORIGINAL_UPLOAD_URL="repository/resources/$APP_ID/二进制发布包"
      NEXUS_UPLOAD_URL="repository/resources/$APP_ID/%E4%BA%8C%E8%BF%9B%E5%88%B6%E5%8F%91%E5%B8%83%E5%8C%85"
    fi
  fi
  if [ -z "$MAIN_PROJECT_DIR" ]; then
    read -r -p "【请输入需要编译的主工程路径】:" MAIN_PROJECT_DIR
    if [ -z "$MAIN_PROJECT_DIR" ]; then
      echo "主工程路径为空,程序退出"
      exit 1
    else
      APP_ID="${MAIN_PROJECT_DIR##*/}"
      ASSEMBLY_OUTPUT_DIRECTORY="$BUILD_PROJECT_DIR/target/$APP_ID"
      NEXUS_ORIGINAL_UPLOAD_URL="repository/resources/$APP_ID/二进制发布包"
      NEXUS_UPLOAD_URL="repository/resources/$APP_ID/%E4%BA%8C%E8%BF%9B%E5%88%B6%E5%8F%91%E5%B8%83%E5%8C%85"
    fi
  fi
  #当主工程目录不为空时需要判断pom.xml文件是否存在
  if [ -n "$MAIN_PROJECT_DIR" ]; then
    if [ ! -d "$MAIN_PROJECT_DIR" ] || [ ! -f "$MAIN_PROJECT_DIR/pom.xml" ]; then
      echo "doesn't find [pom.xml] in the folder [$MAIN_PROJECT_DIR]"
      exit 1
    fi
  fi
  if [ -f "$MAIN_PROJECT_DIR/.gitmodules" ]; then
    ROOT_PROJECT_DIR="$MAIN_PROJECT_DIR"
    ROOT_PROJECT_NAME="${ROOT_PROJECT_DIR##*/}"
  else
    if [ -f "$MAIN_PROJECT_DIR/../.gitmodules" ];then
      cd "$MAIN_PROJECT_DIR/.." || exit
      ROOT_PROJECT_DIR="$(pwd)"
      ROOT_PROJECT_NAME="${ROOT_PROJECT_DIR##*/}"
    fi
  fi
}

#检测是否安装了maven
function checkMaven(){
  if ! java -version >/dev/null 2>&1; then
    echo "jdk未安装，请检查确认."
    end
  fi
  if ! mvn -v >/dev/null 2>&1; then
    echo "maven未安装，请检查确认."
    end
  fi
}

#检测是否安装了git
function checkGit(){
  if ! git version >/dev/null 2>&1; then
    echo "git未安装，请检查确认."
    end
  fi
}

#检测是否安装了curl
function checkCurl(){
  if ! curl --version >/dev/null 2>&1; then
    echo "curl未安装，请检查确认."
    end
  fi
}

function setVersions()
{
  checkMaven
  if [ "$CMD_MODE" != "0" ]; then
    if [ -z "$RELEASE_VERSION" ]; then
      echo "构建的版本号RELEASE_VERSION值为空，请通过命令行传参"
      end
    fi
  else
    read -r -p "【请输入新的版本号】:" RELEASE_VERSION
  fi 
  if [ -z "$RELEASE_VERSION" ]; then
    echo "构建的版本号RELEASE_VERSION值为空"
  else
    echo "[$APP_ID] begin ---------修改pom版本号---------"
    cd "$MAIN_PROJECT_DIR" || exit
    set -x
    mvn versions:set -DnewVersion="$RELEASE_VERSION" -DgenerateBackupPoms=true -DprocessAllModules=true -DallowSnapshots=true
    mvn versions:commit
    set +x
    cd "$BUILD_PROJECT_DIR" || exit
    echo "[$APP_ID] end   ---------修改pom版本号---------"
  fi
  end
}

function cleanIDE()
{
  checkMaven
  echo ""
  echo "[$APP_ID] begin------------清理项目中IDE相关文件------------"
  cd "$BUILD_PROJECT_DIR" || exit
  if [ "$BUILD_TOOL" == "gradle" ];then
    echo "[$APP_ID] 暂未实现此功能"
  else
    set -x
    mvn org.apache.maven.plugins:maven-idea-plugin:clean
    mvn org.apache.maven.plugins:maven-eclipse-plugin:clean
    set +x
  fi
  cd "$MAIN_PROJECT_DIR" || exit
  if [ "$BUILD_TOOL" == "gradle" ];then
    echo "[$APP_ID] 暂未实现此功能"
  else
    set -x
    mvn org.apache.maven.plugins:maven-idea-plugin:clean
    mvn org.apache.maven.plugins:maven-eclipse-plugin:clean
    set +x
  fi
  cd "$BUILD_PROJECT_DIR" || exit
  echo "[$APP_ID] end  ------------清理项目中IDE相关文件------------"
  end
}

function cleanProject()
{
  checkMaven
  echo ""
  echo "[$APP_ID] begin------------清理项目------------"
  #清理构建工程
  cd "$BUILD_PROJECT_DIR" || exit
  if [ "$BUILD_TOOL" == "gradle" ];then
    set -x
    gradle clean
    set +x
  else
    set -x
    mvn clean
    set +x
  fi
  #清理主工程
  cd "$MAIN_PROJECT_DIR" || exit
  if [ "$BUILD_TOOL" == "gradle" ];then
    set -x
    gradle clean
    set +x
  else
    set -x
    mvn clean
    set +x
  fi
  cd "$BUILD_PROJECT_DIR" || exit
  echo "[$APP_ID] end  ------------清理项目------------"
  end
}

function packageProject()
{
  checkMaven
  echo ""
  echo "[$APP_ID] begin-------打包部署包-----"
  echo "[$APP_ID] 打包文件格式:$ASSEMBLY_FORMAT"
  if [ "$DEPLOY_TYPE" == "dev" ];then
    echo "[$APP_ID] 部署类型：开发环境$DEPLOY_TYPE"
  elif [ "$DEPLOY_TYPE" == "test" ];then
    echo "[$APP_ID] 部署类型：测试环境$DEPLOY_TYPE"
  else
    echo "[$APP_ID] 部署类型：生产环境$DEPLOY_TYPE"
  fi
  
  PROFILE_IDS="$1"
  moduleName=""
  cleanFlag=""
  resourcesFilterFlag=""
  cleanCmd=""
  
  if [ "$CMD_MODE" != "0" ]; then
    moduleName="$MODULE_NAME"
    cleanFlag="$CLEAN_FLAG"
    resourcesFilterFlag="$RESOURCE_FILTER_FLAG"
  else
    # 可跟随{groupId}:{artifactId}或者所选模块的相对路径(多个之间以逗号分隔), eg: com.yirong.csp:csp-admin
    read -r -p "【请输入子模块(多个之间以逗号分隔)，为空表示所有】:" moduleName
    read -r -p "【清理构建,1-是;0-否,默认不清理】:" cleanFlag
    read -r -p "【是否启用资源目录过滤,1-是;0-否,默认启用】:" resourcesFilterFlag
  fi
  
  if [ -n "$moduleName" ]; then
    moduleName="-pl $moduleName -am"
  fi
  if [ -n "$cleanFlag" ]; then
    if [ "$cleanFlag" == "1" ];then
      cleanCmd="clean"
    fi
  fi
  
  if [ "$resourcesFilterFlag" != "0" ];then
    resourcesFilterFlag="1"
  fi
  if [ "$resourcesFilterFlag" == "1" ];then
    if [ "$CMD_MODE" != "0" ]; then
      echo "启用资源目录过滤"
    fi
    if [ -n "$PROFILE_IDS" ]; then
      PROFILE_IDS="$PROFILE_IDS,resource-filter"
    else
      PROFILE_IDS="resource-filter"
    fi
  fi
  if [ -n "$PROFILE_IDS" ]; then
    PROFILE_IDS="-P$PROFILE_IDS"
  fi
  
  # 清除构建工程下的target构建目录
  if [ -n "$cleanFlag" ]; then
    if [ "$cleanFlag" == "1" ];then
      if [ "$CMD_MODE" != "0" ]; then
        echo "清理构建目录"
      fi
      cd "$BUILD_PROJECT_DIR" || exit
      if [ "$BUILD_TOOL" == "gradle" ];then
        set -x
        gradle clean
        set +x
      else
        set -x
        mvn clean
        set +x
      fi
    fi
  fi
  
  cd "$MAIN_PROJECT_DIR" || exit
  if [ "$BUILD_TOOL" == "gradle" ];then
    CMD_STR="gradle $cleanCmd build $MAVEN_SNAPSHOTS $MAVEN_OFFLINE -PbuildBoot=true -PversionNo=\"$RELEASE_VERSION\" -Pdeploy.type=\"$DEPLOY_TYPE\" -PassemblyFormat=\"$ASSEMBLY_FORMAT\" -PdistOutputDir=\"$ASSEMBLY_OUTPUT_DIRECTORY\""
    echo "$CMD_STR" && eval "$CMD_STR"
  else
    CMD_STR="mvn $cleanCmd package $MAVEN_SNAPSHOTS $MAVEN_OFFLINE $PROFILE_IDS $moduleName -Ddeploy.type=\"$DEPLOY_TYPE\" -DbuildProjectDir=\"$BUILD_PROJECT_DIR\" -DassemblyOutputDirectory=\"$ASSEMBLY_OUTPUT_DIRECTORY\" -DassemblyFormat=\"$ASSEMBLY_FORMAT\""
    echo "$CMD_STR" && eval "$CMD_STR"
  fi
  cd "$BUILD_PROJECT_DIR" || exit
  echo "[$APP_ID] end  -------打包部署包-----"
  end
}

function generateDockerfile()
{
  checkMaven
  echo ""
  echo "[$APP_ID] begin-------生成Dockerfile-----"
  
  PROFILE_IDS="$1"
  moduleName=""
  cleanFlag="0"
  cleanCmd=""
  
  if [ "$CMD_MODE" != "0" ]; then
    moduleName="$MODULE_NAME"
    cleanFlag="$CLEAN_FLAG"
  else
    # 可跟随{groupId}:{artifactId}或者所选模块的相对路径(多个之间以逗号分隔), eg: com.yirong.csp:csp-admin
    read -r -p "【请输入子模块(多个之间以逗号分隔)，为空表示所有】:" moduleName
    read -r -p "【清理构建,1-是;0-否】:" cleanFlag
  fi
  if [ -n "$moduleName" ]; then
    moduleName="-pl $moduleName -am"
  fi
  if [ -n "$cleanFlag" ]; then
    if [ "$cleanFlag" == "1" ];then
      cleanCmd="clean"
    fi
  fi
  
  # 清除构建工程下的target构建目录
  if [ -n "$cleanFlag" ]; then
    if [ "$cleanFlag" == "1" ];then
      if [ "$CMD_MODE" != "0" ]; then
        echo "清理构建目录"
      fi
      cd "$BUILD_PROJECT_DIR" || exit
      if [ "$BUILD_TOOL" == "gradle" ];then
        set -x
        gradle clean
        set +x
      else
        set -x
        mvn clean
        set +x
      fi
    fi
  fi
  
  cd "$MAIN_PROJECT_DIR" || exit
  if [ "$BUILD_TOOL" == "gradle" ];then
    CMD_STR="gradle $cleanCmd validate -PbuildBoot=true -PversionNo=\"$RELEASE_VERSION\" -PassemblyFormat=\"$ASSEMBLY_FORMAT\" -PdistOutputDir=\"$ASSEMBLY_OUTPUT_DIRECTORY\""
    echo "$CMD_STR" && eval "$CMD_STR"
  else
    CMD_STR="mvn $cleanCmd validate -P$PROFILE_IDS $moduleName -Ddeploy.type=\"$DEPLOY_TYPE\" -DbuildProjectDir=\"$BUILD_PROJECT_DIR\" -DassemblyOutputDirectory=\"$ASSEMBLY_OUTPUT_DIRECTORY\" -DassemblyFormat=\"$ASSEMBLY_FORMAT\""
    echo "$CMD_STR" && eval "$CMD_STR"
  fi
  cd "$BUILD_PROJECT_DIR" || exit
  echo "[$APP_ID] end  -------生成Dockerfile-----"
  end
}

function installProject()
{
  checkMaven
  echo ""
  echo "[$APP_ID] begin---------部署到本地仓库---------"
  moduleName=""
  cleanFlag="0"
  cleanCmd=""
  
  if [ "$CMD_MODE" != "0" ]; then
    moduleName="$MODULE_NAME"
    cleanFlag="$CLEAN_FLAG"
  else
    # 可跟随{groupId}:{artifactId}或者所选模块的相对路径(多个之间以逗号分隔), eg: com.yirong.csp:csp-admin
    read -r -p "【请输入子模块(多个之间以逗号分隔)，为空表示所有】:" moduleName
    read -r -p "【是否clean,1-是;0-否】:" cleanFlag
  fi
  if [ -n "$moduleName" ]; then
    moduleName="-pl $moduleName -am"
  fi
  if [ -n "$cleanFlag" ]; then
    if [ "$cleanFlag" == "1" ];then
      cleanCmd="clean"
    fi
  fi
  cd "$MAIN_PROJECT_DIR" || exit
  if [ "$BUILD_TOOL" == "gradle" ];then
    CMD_STR="gradle $cleanCmd publishToMavenLocal -PversionNo=\"$RELEASE_VERSION\""
    echo "$CMD_STR" && eval "$CMD_STR"
  else
    CMD_STR="mvn $cleanCmd install $moduleName"
    echo "$CMD_STR" && eval "$CMD_STR"
  fi
  cd "$BUILD_PROJECT_DIR" || exit
  echo "[$APP_ID] end  ---------部署到本地仓库---------"
  end
}

function deployProject()
{
  checkMaven
  echo ""
  echo "[$APP_ID] begin---------部署到远程仓库---------"
  moduleName=""
  cleanFlag="0"
  cleanCmd=""
  
  if [ "$CMD_MODE" != "0" ]; then
    moduleName="$MODULE_NAME"
    cleanFlag="$CLEAN_FLAG"
  else
    # 可跟随{groupId}:{artifactId}或者所选模块的相对路径(多个之间以逗号分隔), eg: com.yirong.csp:csp-admin
    read -r -p "【请输入子模块(多个之间以逗号分隔)，为空表示所有】:" moduleName
    read -r -p "【是否clean,1-是;0-否】:" cleanFlag
  fi
  if [ -n "$moduleName" ]; then
    moduleName="-pl $moduleName -am"
  fi
  if [ -n "$cleanFlag" ]; then
    if [ "$cleanFlag" == "1" ];then
      cleanCmd="clean"
    fi
  fi
  cd "$MAIN_PROJECT_DIR" || exit
  if [ "$BUILD_TOOL" == "gradle" ];then
    CMD_STR="gradle $cleanCmd publishMavenPublicationToMavenRepository -PversionNo=\"$RELEASE_VERSION\" -Pnexus.url=\"$NEXUS_URL\" -Pnexus.userName=\"$NEXUS_USERNAME\" -Pnexus.password=\"$NEXUS_PASSWORD\""
    echo "$CMD_STR" && eval "$CMD_STR"
  else
    CMD_STR="mvn $cleanCmd deploy $moduleName"
    echo "$CMD_STR" && eval "$CMD_STR"
  fi    
  cd "$BUILD_PROJECT_DIR" || exit
  echo "[$APP_ID] end  ---------部署到远程仓库---------"
  end
}

function deployParentProject()
{
  checkMaven
  echo ""
  TASK_NAME="$1"
  cleanFlag="0"
  cleanCmd=""
  
  if [ "$CMD_MODE" != "0" ]; then
    cleanFlag="$CLEAN_FLAG"
  else
    read -r -p "【是否clean,1-是;0-否】:" cleanFlag
    read -r -p "【请输入新的版本号】:" RELEASE_VERSION
  fi
  
  if [ -z "$RELEASE_VERSION" ]; then
    echo "构建的版本号RELEASE_VERSION值为空"
    end
  fi
  
  cd "$MAIN_PROJECT_DIR" || exit
  echo "[$APP_ID] begin ---------修改pom版本号---------"
  set -x
  mvn versions:set -DnewVersion="$RELEASE_VERSION" -DgenerateBackupPoms=true -DprocessAllModules=false -DallowSnapshots=true
  set +x
  echo "[$APP_ID] end   ---------修改pom版本号---------"
  echo ""
  echo "[$APP_ID] begin---------部署到仓库---------"
  if [ -n "$cleanFlag" ]; then
    if [ "$cleanFlag" == "1" ];then
      cleanCmd="clean"
    fi
  fi
  if [ "$BUILD_TOOL" == "gradle" ];then
    echo "[$APP_ID] 待补充"
  else
    CMD_STR="mvn $cleanCmd $TASK_NAME -N"
    echo "$CMD_STR" && eval "$CMD_STR"
  fi
  echo "[$APP_ID] end  ---------部署到仓库---------"
  echo ""
  echo "[$APP_ID] begin ---------回滚pom版本号---------"
  mvn versions:revert
  echo "[$APP_ID] end   ---------回滚pom版本号---------"
  cd "$BUILD_PROJECT_DIR" || exit
  end   
}

function release2Nexus()
{
  checkCurl
  echo ""
  echo "[$APP_ID] begin-----发布部署包到Nexus私服-----"
  
  moduleName=""
  
  if [ "$CMD_MODE" != "0" ]; then
    moduleName="$MODULE_NAME"
  else
    read -r -p "【请输入发布的版本号】:" RELEASE_VERSION
    read -r -p "【请输入发布的模块名(多个之间以逗号分隔)，为空表示所有】:" moduleName
    #read -r -p "【请输入发布的nexus地址,为空默认为$DEFAULT_NEXUS_URL】:" NEXUS_URL
    #read -r -p "【请输入发布的nexus用户名,为空默认为$DEFAULT_NEXUS_USERNAME】:" NEXUS_USERNAME
    #read -r -p "【请输入发布的nexus用户密码,为空默认为$DEFAULT_NEXUS_PASSWORD】:" NEXUS_PASSWORD    
  fi 
  if [ -z "$RELEASE_VERSION" ]; then
    echo "发布的版本号RELEASE_VERSION值为空"
    end
  fi
  if [ -z "$NEXUS_URL" ]; then
    NEXUS_URL="$DEFAULT_NEXUS_URL"
  fi
  if [ -z "$NEXUS_USERNAME" ]; then
    NEXUS_USERNAME="$DEFAULT_NEXUS_USERNAME"
  fi
  if [ -z "$NEXUS_PASSWORD" ]; then
    NEXUS_PASSWORD="$DEFAULT_NEXUS_PASSWORD"
  fi
  if [ ! -d "$ASSEMBLY_OUTPUT_DIRECTORY" ] ; then
    echo "目录$ASSEMBLY_OUTPUT_DIRECTORY不存在"
    echo ""
  else
    if [ ! -d "$ASSEMBLY_OUTPUT_DIRECTORY/$ASSEMBLY_FORMAT/$RELEASE_VERSION" ] ; then
      echo "目录$ASSEMBLY_OUTPUT_DIRECTORY/$ASSEMBLY_FORMAT/$RELEASE_VERSION不存在"
    else
      cd "$ASSEMBLY_OUTPUT_DIRECTORY/$ASSEMBLY_FORMAT/$RELEASE_VERSION" || exit
      if [ -n "$moduleName" ]; then
        for var in ${moduleName//,/ }
        do
          RESULT_APPS=$(find . -maxdepth 1 -name "$var-$RELEASE_VERSION.$ASSEMBLY_FORMAT" -type f)
          for RESULT_APP in $RESULT_APPS
          do
            RESULT_APP_NAME="${RESULT_APP##*/}"
            CMD_STR="curl -v -u $NEXUS_USERNAME:$NEXUS_PASSWORD --upload-file \"$RESULT_APP_NAME\" \"$NEXUS_URL/$NEXUS_UPLOAD_URL/$RELEASE_VERSION/$RESULT_APP_NAME\""
            echo "$CMD_STR" && eval "$CMD_STR"
          done
        done
      else
        RESULT_APPS=$(find . -maxdepth 1 -name "*-$RELEASE_VERSION.$ASSEMBLY_FORMAT" -type f)
        for RESULT_APP in $RESULT_APPS
        do
          RESULT_APP_NAME="${RESULT_APP##*/}"
          CMD_STR="curl -v -u $NEXUS_USERNAME:$NEXUS_PASSWORD --upload-file \"$RESULT_APP_NAME\" \"$NEXUS_URL/$NEXUS_UPLOAD_URL/$RELEASE_VERSION/$RESULT_APP_NAME\""
          echo "$CMD_STR" && eval "$CMD_STR"
        done
      fi
    fi
  fi 
  cd "$BUILD_PROJECT_DIR" || exit
  echo "[$APP_ID] end-------发布部署包到Nexus私服-----"
  end
}

function gitPull()
{
  checkGit
  echo ""
  echo "[$APP_ID] begin-----git更新代码-----"
  if [ -z "$ROOT_PROJECT_DIR" ]; then   
    cd "$MAIN_PROJECT_DIR" || exit
    export LC_ALL=en_US.UTF-8
    git pull
    cd "$BUILD_PROJECT_DIR" || exit
  else
    cd "$ROOT_PROJECT_DIR" || exit
    export LC_ALL=en_US.UTF-8
    git submodule update --remote --merge
    git pull
    cd "$BUILD_PROJECT_DIR" || exit
  fi
  echo "[$APP_ID] end-----git更新代码-----"
  end
}

function gitTag()
{
  checkGit
  if [ "$CMD_MODE" == "0" ]; then
    read -r -p "【请输入打标签的版本号】:" RELEASE_VERSION
  fi
  if [ -z "$RELEASE_VERSION" ]; then
    echo "提交的版本号RELEASE_VERSION值为空"
    end
  fi
  if [ -z "$ROOT_PROJECT_DIR" ]; then
    cd "$MAIN_PROJECT_DIR" || exit
  else
    cd "$ROOT_PROJECT_DIR" || exit
  fi
  echo ""
  echo "[$APP_ID] begin-----git生成标签-----"
  export LC_ALL=en_US.UTF-8
  git tag "v$RELEASE_VERSION" -m "发布版本$RELEASE_VERSION"
  git push origin "v$RELEASE_VERSION"
  cd "$BUILD_PROJECT_DIR" || exit
  echo "[$APP_ID] end-----git生成标签-----"
  end
}

function gitPushPom()
{
  checkGit
  if [ -z "$ROOT_PROJECT_DIR" ]; then
    echo "未找到submodule工程，请手工提交代码！"
    end
  fi
  POM_FILE="pom.xml"
  echo ""
  echo "[$APP_ID] begin ---------git提交工程中的$POM_FILE---------"
  cd "$ROOT_PROJECT_DIR" || exit
  submoduleNames=""
  
  if [ "$CMD_MODE" != "0" ]; then
    submoduleNames="$MODULE_NAME"
  else
    read -r -p "【请输入子工程名称(多个之间以逗号分隔)，为空表示所有】:" submoduleNames
    read -r -p "【请输入提交的版本号】:" RELEASE_VERSION
  fi
  if [ -z "$RELEASE_VERSION" ]; then
    echo "提交的版本号RELEASE_VERSION值为空"
    end
  fi
  local RESULT_SUBMODULE_NAMES SUBMODULE_NAMES
  RESULT_SUBMODULE_NAMES=""
  if [ -n "$submoduleNames" ]; then
    SUBMODULE_NAMES=${submoduleNames//,/ }
  else
    SUBMODULE_NAMES=$(ls .git/modules)
  fi
  #提交子工程
  export LC_ALL=en_US.UTF-8
  for submoduleName in $SUBMODULE_NAMES
  do
    if [ ! -d "$ROOT_PROJECT_DIR/.git/modules/$submoduleName" ]; then
      echo "子工程[$submoduleName]不存在"
    else
      cd "$ROOT_PROJECT_DIR/.git/modules/$submoduleName" || exit
      if [ -f "config" ]; then
        local SUBMODULE_PATH SUBMODULE_REMOTE SUBMODULE_BRANCH
        SUBMODULE_PATH=$(grep "worktree =" config | awk '{print $3}')
        SUBMODULE_REMOTE=$(grep "remote =" config | awk '{print $3}')
        SUBMODULE_BRANCH=$(grep "merge =" config | awk '{print $3}')
        if [ -z "$SUBMODULE_REMOTE" ] || [ -z "$SUBMODULE_BRANCH" ]; then
          echo "未能获取到子工程[$submoduleName]的代码分支，请确认!"
        else
          if [ -n "$SUBMODULE_PATH" ] && [ -d "$SUBMODULE_PATH" ]; then
            cd "$ROOT_PROJECT_DIR/.git/modules/$submoduleName/$SUBMODULE_PATH" || exit
            echo ""
            echo "-------------------------------------------------------------------------------------------------"
            echo "提交子工程[$submoduleName]中所有的$POM_FILE,代码分支$SUBMODULE_BRANCH,子工程路径:$(pwd)"
            echo "-------------------------------------------------------------------------------------------------"
            CMD_STR="git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree fetch origin"
            echo "$CMD_STR" && eval "$CMD_STR"
            CHECK_RESULT=$(git status | grep $POM_FILE | awk '{print $2}')
            if [ -z "$CHECK_RESULT" ]; then
              echo "未检测到$POM_FILE发生修改"
            else
              SUBMIT_FLAG=0
              for var in $CHECK_RESULT
              do
                if [[ ! $var =~ ^"target/" ]] && [[ ! $var =~ "/target/" ]] ; then
                  CMD_STR="git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks add -f -- $var"
                  echo "$CMD_STR" && eval "$CMD_STR"
                  SUBMIT_FLAG=1
                fi
              done
              if [[ "$SUBMIT_FLAG" == "1" ]]  ; then
                CMD_STR="git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks commit -m \"构建工具-版本号升级为$RELEASE_VERSION\""
                echo "$CMD_STR" && eval "$CMD_STR"
                CMD_STR="git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks push -v \"$SUBMODULE_REMOTE\" \"${SUBMODULE_BRANCH/refs\/heads\//}\""
                echo "$CMD_STR" && eval "$CMD_STR"
                CMD_STR="git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree fetch origin"
                echo "$CMD_STR" && eval "$CMD_STR"
                RESULT_SUBMODULE_NAMES="$RESULT_SUBMODULE_NAMES,$submoduleName"
              fi
            fi
            echo ""
          fi
        fi
      fi
    fi
  done
  #更新主工程，并提交主工程下的submodule
  if [ -n "$RESULT_SUBMODULE_NAMES" ]; then
    RESULT_SUBMODULE_NAMES="${RESULT_SUBMODULE_NAMES:1}"
    cd "$ROOT_PROJECT_DIR/.git" || exit
    if [ -f "config" ]; then
      local MODULE_REMOTE MODULE_BRANCH
      MODULE_REMOTE=$(grep "remote = " config | awk '{print $3}')
      MODULE_BRANCH=$(grep "merge = " config | awk '{print $3}')
      if [ -z "$MODULE_REMOTE" ] || [ -z "$MODULE_BRANCH" ]; then
        echo "未能获取到根工程[$ROOT_PROJECT_NAME]的代码分支，请确认!"
      else
        cd "$ROOT_PROJECT_DIR" || exit
        echo ""
        echo "-------------------------------------------------------------------------------------------------"
        echo "提交根工程[$ROOT_PROJECT_NAME]中所有的$POM_FILE,代码分支$MODULE_BRANCH,子工程路径:$(pwd)"
        echo "-------------------------------------------------------------------------------------------------"
        echo ""
        CMD_STR="git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree fetch origin"
        echo "$CMD_STR" && eval "$CMD_STR"
        for SUBMODULE in ${RESULT_SUBMODULE_NAMES//,/ }
        do
          CMD_STR="git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks add \"$SUBMODULE/\""
          echo "$CMD_STR" && eval "$CMD_STR"
        done
        CMD_STR="git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks commit -m \"构建工具-版本升级$RELEASE_VERSION\""
        echo "$CMD_STR" && eval "$CMD_STR"
        CMD_STR="git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree --no-optional-locks push -v \"$MODULE_REMOTE\" \"${MODULE_BRANCH/refs\/heads\//}\""
        echo "$CMD_STR" && eval "$CMD_STR"
        CMD_STR="git -c color.branch=false -c color.diff=false -c color.status=false -c diff.mnemonicprefix=false -c core.quotepath=false -c credential.helper=sourcetree fetch origin"
        echo "$CMD_STR" && eval "$CMD_STR"
      fi
    fi
  fi
  cd "$BUILD_PROJECT_DIR" || exit
  echo "[$APP_ID] end   ---------git提交工程中的$POM_FILE---------"
  end
}

function gitPublish()
{
  checkGit
  if [ -z "$ROOT_PROJECT_DIR" ]; then
    echo "未找到submodule工程，请手工发布代码！"
    end
  fi
  if [ "$CMD_MODE" != "0" ]; then
    if [ -z "$RELEASE_VERSION" ]; then
      echo "发布的版本号RELEASE_VERSION值为空，请通过命令行传参"
      end
    fi
  else
    read -r -p "【请输入发布的版本号】:" RELEASE_VERSION
  fi
  if [ -z "$RELEASE_VERSION" ]; then
    echo "发布的版本号RELEASE_VERSION值为空"
  else
    echo "[$APP_ID] begin   ---------git代码发布,版本号:$RELEASE_VERSION---------"
    TEMP_CMD_MODE=$CMD_MODE
    #设置为其他模式，防止以下函数中调用end函数非命令行模式循环调用init方法或者退出
    CMD_MODE="2"
    #更新代码、修改版本号、提交版本号文件、打标签(非快照版)
    gitPull
    setVersions
    gitPushPom
    if [[ ! $RELEASE_VERSION =~ "-SNAPSHOT"$ ]] ; then
      gitTag
    fi
    CMD_MODE=$TEMP_CMD_MODE
    echo "[$APP_ID] end   ---------git代码发布,版本号:$RELEASE_VERSION---------"
  fi
  end
}

function setBuildParam()
{
  read -r -p "【设置部署类型，dev-开发;test-测试;prod-生产】:" DEPLOY_TYPE
  read -r -p "【设置构建工具，支持maven、gradle】:" BUILD_TOOL
  read -r -p "【设置构建版本号】:" RELEASE_VERSION
  read -r -p "【设置打包文件格式,支持zip、tar、tar.gz、dir】:" ASSEMBLY_FORMAT
  read -r -p "【设置Nexus地址】:" NEXUS_URL
  read -r -p "【设置Nexus用户名】:" NEXUS_USERNAME
  read -r -p "【设置Nexus用户密码】:" NEXUS_PASSWORD
  read -r -p "【强制去远程参考更新snapshot包,1-是;0-否】:" MAVEN_SNAPSHOTS
  read -r -p "【离线执行命令,即不去远程仓库更新包,1-是;0-否】:" MAVEN_OFFLINE
  
  if [ "$DEPLOY_TYPE" != "dev" ] && [ "$DEPLOY_TYPE" != "test" ] && [ "$DEPLOY_TYPE" != "prod" ]; then
    echo "部署类型参数设置有误，设置为默认值prod"
    DEPLOY_TYPE="prod"
  fi
  if [ "$BUILD_TOOL" != "gradle" ]; then
    BUILD_TOOL="maven"
  fi
  if [ "$ASSEMBLY_FORMAT" != "tar" ] && [ "$ASSEMBLY_FORMAT" != "tar.gz" ] && [ "$ASSEMBLY_FORMAT" != "dir" ]; then
    ASSEMBLY_FORMAT="zip"
  fi
  if [ -z "$NEXUS_URL" ]; then
    NEXUS_URL="$DEFAULT_NEXUS_URL"
  fi
  if [ -z "$NEXUS_USERNAME" ]; then
    NEXUS_USERNAME="$DEFAULT_NEXUS_USERNAME"
  fi
  if [ -z "$NEXUS_PASSWORD" ]; then
    NEXUS_PASSWORD="$DEFAULT_NEXUS_PASSWORD"
  fi  
  if [ "$MAVEN_SNAPSHOTS" == "1" ];then
    MAVEN_SNAPSHOTS="-U"
  else
    MAVEN_SNAPSHOTS=""
  fi
  if [ "$MAVEN_OFFLINE" == "1" ];then
    MAVEN_OFFLINE="-o"
  else
    MAVEN_OFFLINE=""
  fi
  displaySettingParam
}

function displaySettingParam(){
  echo "[$APP_ID] 构建项目工程目录：$BUILD_PROJECT_DIR"
  echo "[$APP_ID] 构建输出目录：$ASSEMBLY_OUTPUT_DIRECTORY"
  echo "[$APP_ID] 项目根工程目录：$ROOT_PROJECT_DIR"
  echo "[$APP_ID] 项目主工程目录：$MAIN_PROJECT_DIR"
  
  if [ "$DEPLOY_TYPE" == "dev" ];then
    echo "[$APP_ID] 部署类型：开发环境$DEPLOY_TYPE"
  elif [ "$DEPLOY_TYPE" == "test" ];then
    echo "[$APP_ID] 部署类型：测试环境$DEPLOY_TYPE"
  else
    echo "[$APP_ID] 部署类型：生产环境$DEPLOY_TYPE"
  fi
  echo "[$APP_ID] 构建工具：$BUILD_TOOL"
  echo "[$APP_ID] 打包文件格式：$ASSEMBLY_FORMAT"
  echo "[$APP_ID] 发布版本号：$RELEASE_VERSION"
  if [ "$MAVEN_SNAPSHOTS" == "-U" ];then
    echo "[$APP_ID] 强制去远程参考更新snapshot包：是"
  else
    echo "[$APP_ID] 强制去远程参考更新snapshot包：否"
  fi
  if [ "$MAVEN_OFFLINE" == "-o" ];then
    echo "[$APP_ID] 离线执行命令,即不去远程仓库更新包：是"
  else
    echo "[$APP_ID] 离线执行命令,即不去远程仓库更新包：否"
  fi
  echo "[$APP_ID] 发布的Nexus地址：$NEXUS_URL/$NEXUS_ORIGINAL_UPLOAD_URL/$RELEASE_VERSION"
  echo "[$APP_ID] 发布的Nexus用户名：$NEXUS_USERNAME"
  end
}

function help()
{
  echo ""
  echo "-------------------------------------------------【功能参数说明】-------------------------------------------------"
  echo "$  -f:功能代码                                                        -l:主工程路径                              $"
  echo "$                                                                                                                $"
  echo "$  -v:构建版本号                                                                                                 $"
  echo "$                                                                                                                $"
  echo "$  -m:模块名称(例如: com.yirong.csp:csp-admin)                                                                   $"
  echo "$  -c:清理构建(1-是,0-否，默认1)                                      -r:启用资源目录过滤(1-是,0-否，默认1)      $"
  echo "$  -a:打包文件格式(支持zip、tar、tar.gz、dir，默认zip)                -b:构建工具(支持maven、gradle，默认maven)  $"
  echo "$  -d:部署类型(dev-开发;test-测试;prod-生产，默认prod)                                                           $"
  echo "$  -o:离线执行命令(1-是,0-否，默认0)                                  -s:snapshots包强制更新(1-是,0-否，默认0)   $"
  echo "$                                                                                                                $"
  echo "$  -n:nexus访问地址(默认: $DEFAULT_NEXUS_URL)                -u:nexus用户名(默认: $DEFAULT_NEXUS_USERNAME)        $"
  echo "$  -p:nexus用户密码(默认: $DEFAULT_NEXUS_PASSWORD)                                                                           $"
  echo "$                                                                                                                $"
  echo "-------------------------------------------------【功能命令行调用】-----------------------------------------------"
  echo "11.修改pom版本号          : sh $SCRIPT_FILE_NAME -f \"11\" -l \"主工程路径\" -v \"版本号\"                                    "  
  echo "21.清理项目               : sh $SCRIPT_FILE_NAME -f \"21\" -l \"主工程路径\"                                                "
  echo "22.打包                   : sh $SCRIPT_FILE_NAME -f \"22\" -l \"主工程路径\" -m \"模块组件名\" -c \"清理构建\" -r \"资源目录过滤\""
  echo "23.打包(BootJar)          : sh $SCRIPT_FILE_NAME -f \"23\" -l \"主工程路径\" -m \"模块组件名\" -c \"清理构建\" -r \"资源目录过滤\""
  echo "24.打包(BootJar全分离)    : sh $SCRIPT_FILE_NAME -f \"24\" -l \"主工程路径\" -m \"模块组件名\" -c \"清理构建\" -r \"资源目录过滤\""
  echo "25.打包(Common Jar)       : sh $SCRIPT_FILE_NAME -f \"25\" -l \"主工程路径\" -m \"模块组件名\" -c \"清理构建\" -r \"资源目录过滤\""
  echo "26.生成Dockerfile         : sh $SCRIPT_FILE_NAME -f \"26\" -l \"主工程路径\" -m \"模块组件名\" -c \"清理构建\"                "
  echo "31.安装到本地仓库         : sh $SCRIPT_FILE_NAME -f \"31\" -l \"主工程路径\" -m \"模块组件名\" -c \"清理构建\"                  "
  echo "32.部署到Nexus私服        : sh $SCRIPT_FILE_NAME -f \"32\" -l \"主工程路径\" -m \"模块组件名\" -c \"清理构建\"                  "
  echo "33.发布部署包到Nexus私服  : sh $SCRIPT_FILE_NAME -f \"33\" -l \"主工程路径\" -m \"模块组件名\" -v \"发布版本号\"                "
  echo "34.发布父pom到Nexus私服   : sh $SCRIPT_FILE_NAME -f \"34\" -l \"主工程路径\" -v \"发布版本号\" -c \"清理构建\"                  "
  echo "35.安装父pom到本地仓库    : sh $SCRIPT_FILE_NAME -f \"35\" -l \"主工程路径\" -v \"发布版本号\" -c \"清理构建\"                  "
  echo "36.安装并发布父pom到仓库  : sh $SCRIPT_FILE_NAME -f \"36\" -l \"主工程路径\" -v \"发布版本号\" -c \"清理构建\"                  "
  echo "41.git更新代码            : sh $SCRIPT_FILE_NAME -f \"41\" -l \"主工程路径\"                                                "
  echo "42.git生成标签            : sh $SCRIPT_FILE_NAME -f \"42\" -l \"主工程路径\" -v \"发布版本号\"                                "
  echo "43.git提交pom.xml         : sh $SCRIPT_FILE_NAME -f \"43\" -l \"主工程路径\" -v \"发布版本号\"                               "
  echo "44.git代码发布            : sh $SCRIPT_FILE_NAME -f \"44\" -l \"主工程路径\" -v \"发布版本号\"                                "
  echo " 0.帮助(help)             : sh $SCRIPT_FILE_NAME -f \"0\"                                                                 "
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
  echo "$                   基于统一开发平台CSP的业务系统项目构建                    $"
  echo "$                                                                            $"
  echo "$                         YiRong All Right Reserved                          $"
  echo "$                           Copyright 2002 - 现在                            $"
  echo "$                                                                            $"
  echo "$        -----------------------【pom版本号管理】--------------------        $"
  echo "$        $       11.修改pom版本号                                   $        $"
  echo "$                                                                            $"
  echo "$        -----------------------【项目构建打包】---------------------        $"
  echo "$        $       21.清理项目                22.打包                 $        $"    
  echo "$        $       23.打包(BootJar)           24.打包(BootJar全分离)  $        $"
  echo "$        $       25.打包(Common Jar)        26.生成Dockerfile       $        $"
  echo "$                                                                            $"
  echo "$        -----------------------【项目发布】-------------------------        $" 
  echo "$        $       31.安装到本地仓库          32.部署到Nexus私服      $        $"
  echo "$        $       33.发布部署包到Nexus私服   34.发布父pom到Nexus私服 $        $"
  echo "$        $       35.安装父pom到本地仓库     36.安装并发布父pom到仓库$        $"
  echo "$                                                                            $"    
  echo "$        -----------------------【gitlab代码管理】-------------------        $"
  echo "$        $       41.git更新代码             42.git生成标签          $        $"
  echo "$        $       43.git提交pom.xml          44.git代码发布          $        $"
  echo "$                                                                            $"
  echo "$        -----------------------【其他】-----------------------------        $"
  echo "$        $       91.设置构建参数            92.显示构建参数         $        $"
  echo "$        $       93.清理项目中IDE相关文件                           $        $"
  echo "$        $       98.清除(clear)             99.退出(quit/exit)      $        $"
  echo "$        $        0.帮助(help)                                      $        $"
  echo "$                                                                            $"
  echo "=============================================================================="
  echo ""
  #初始化主工程路径
  initMainProjectDir
  #选择功能
  n=""
  if [ -n "$FUNCTION_CODE" ]; then
    n="$FUNCTION_CODE"
  else
    read -r -p "【请选择】:" n
  fi
  echo "[$APP_ID] 需要编译的主工程路径[$MAIN_PROJECT_DIR],输入的功能代码[$n]"
  echo "[$APP_ID] 构建工具:$BUILD_TOOL, 构建文件格式:$ASSEMBLY_FORMAT"
  case $n in
    "11")
      setVersions
    ;;
    "21")
      cleanProject
    ;;
    "22")
      packageProject
    ;;
    "23")
      packageProject boot
    ;;
    "24")
      packageProject boot-non-exists,boot
    ;;
    "25")
      packageProject flat,boot
    ;;
    "26")
      generateDockerfile boot
    ;;
    "31")
      installProject
    ;;
    "32")
      deployProject
    ;;
    "33")
      release2Nexus
    ;;
    "34")
      deployParentProject deploy
    ;;
    "35")
      deployParentProject install
    ;;
    "36")
      deployParentProject "install deploy"
    ;;
    "41")
      gitPull
    ;;
    "42")
      gitTag
    ;;
    "43")
      gitPushPom
    ;;
    "44")
      gitPublish
    ;;
    "91")
      setBuildParam
    ;;
    "92")
      displaySettingParam
    ;;
    "93")
      cleanIDE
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
