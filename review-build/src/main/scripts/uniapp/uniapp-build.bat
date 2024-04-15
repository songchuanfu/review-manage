@echo off

set APP_HOME=%1%
set UNIAPP_TYPE=%2%

cd /d %APP_HOME%

@echo npm config set registry https://registry.npm.taobao.org
call npm config set registry https://registry.npm.taobao.org
@echo npm install
call npm install
@echo npm run build:%UNIAPP_TYPE%
call npm run build:%UNIAPP_TYPE%
