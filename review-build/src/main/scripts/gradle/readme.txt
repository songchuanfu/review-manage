gradle的脚本是从src/main/scripts/maven目录下拷贝过来的，做以下调整：

======================================================
   startup.bat、startup.sh、shutdown.bat、shutdown.sh
======================================================
A、将\替换成\\
B、将$替换成\$
C、然后再按照以下进行操作

==============================
   startup.bat
==============================
替换
set "MAIN_CLASS=#MAINCLASS#"
set "EXTRA_JVM_ARGUMENTS=#EXTRA_JVM_ARGUMENTS#"
为
set "MAIN_CLASS=${mainClassName}"
set "EXTRA_JVM_ARGUMENTS=${optsEnvironmentVar}"

==============================
   startup.sh
==============================
替换
MAIN_CLASS=@MAINCLASS@
EXTRA_JVM_ARGUMENTS="@EXTRA_JVM_ARGUMENTS@"
为
MAIN_CLASS=${mainClassName}
EXTRA_JVM_ARGUMENTS="${optsEnvironmentVar}"
