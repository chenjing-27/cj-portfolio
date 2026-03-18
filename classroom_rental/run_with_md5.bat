@echo off
chcp 65001 > nul
echo 启动教室预约管理系统（MD5密码加密版）
echo ====================================
echo.

echo 正在编译项目...
javac -cp "mysql-connector-j-8.0.33.jar" -d . util/*.java
javac -cp ".;mysql-connector-j-8.0.33.jar" -d . Main/*.java

if %errorlevel% neq 0 (
    echo 编译失败！请检查Java环境配置。
    pause
    exit /b 1
)

echo 编译成功！
echo.

echo 系统功能说明：
echo - 支持MD5密码加密
echo - 向后兼容明文密码
echo - 自动检测密码格式
echo - 提供密码升级工具
echo.

echo 启动系统...
java -cp ".;mysql-connector-j-8.0.33.jar" -Dfile.encoding=UTF-8 Main.Main

pause
