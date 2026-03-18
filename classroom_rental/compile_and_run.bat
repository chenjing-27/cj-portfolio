@echo off
chcp 65001 > nul
echo 正在编译项目...

REM 编译所有Java文件
echo 编译util包...
javac -cp "mysql-connector-j-8.0.33.jar" -d . util/*.java

echo 编译student包...
javac -cp ".;mysql-connector-j-8.0.33.jar" -d . student/*.java

echo 编译admin包...
javac -cp ".;mysql-connector-j-8.0.33.jar" -d . admin/*.java

echo 编译Main包...
javac -cp ".;mysql-connector-j-8.0.33.jar" -d . Main/*.java

echo 编译完成，正在启动程序...
echo.

REM 运行程序
java -cp ".;mysql-connector-j-8.0.33.jar" -Dfile.encoding=UTF-8 Main.Main

pause
