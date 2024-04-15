#!/bin/bash

APP_HOME="$1"
UNIAPP_TYPE="$2"

cd $APP_HOME

echo "npm config set registry https://registry.npm.taobao.org"
npm config set registry https://registry.npm.taobao.org
echo "npm install"
npm install
echo "npm run build:$UNIAPP_TYPE"
npm run build:$UNIAPP_TYPE
