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

APP_HOME="$(dirname "$PRG")/.."

# make it fully qualified
cd "$APP_HOME" || exit
APP_HOME="$(pwd)"
APP_NAME="${APP_HOME##*/}"

i=0
APP_JAR_NAME=""
SEARCH_JAR_NAME="*.jar"
for JAR_FILENAME in ./$SEARCH_JAR_NAME
do
  APP_JAR_NAME="${JAR_FILENAME##*/}"
  (( i++ ))
done
if [ "$APP_JAR_NAME" == "$SEARCH_JAR_NAME" ] ; then
  echo "cannot match the jar file in the folder [$APP_HOME],cannot stop service."
  exit 1
fi
if [ "$i" != "1" ]; then
  echo "match multiple jar file in the folder [$APP_HOME],cannot stop service."
  exit 1
fi

APP_JAR_FULL_NAME="$APP_HOME/$APP_JAR_NAME"
echo "find the jar [$APP_JAR_FULL_NAME]"

APP_PID=$(eval "ps -ef|grep \"\-Dbasedir=$APP_HOME/\"" |grep -v grep|awk '{print $2}')
if [ -n "$APP_PID" ] ; then
  INPUT_APP_PID=appid
  read -r -p "please input process id [$APP_PID] to shutdown this program:" INPUT_APP_PID
  if [ "$APP_PID" == "$INPUT_APP_PID" ];then
    echo "Try shutdown using kill"
    kill -9 "$APP_PID"
    echo "shutdown process [$APP_PID] of the project [$APP_NAME]"
    if [ -f "$APP_HOME/bin/application.pid" ] ; then
      rm -fr "$APP_HOME/bin/application.pid"
    fi
  else
    echo "[$INPUT_APP_PID] is error, the correct process id is $APP_PID"
  fi
else
  echo "the project [$APP_NAME] is not running"
fi