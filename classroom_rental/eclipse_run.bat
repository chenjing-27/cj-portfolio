@echo off
chcp 65001 > nul
echo 正在启动Eclipse编译版本...
java -cp ".;mysql-connector-j-8.0.33.jar" -Dfile.encoding=UTF-8 Main.Main
pause