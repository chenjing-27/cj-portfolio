@echo off
chcp 65001 > nul
echo 立即加密数据库密码
echo ==================
echo.

echo 正在编译加密工具...
javac -cp "mysql-connector-j-8.0.33.jar" encrypt_now.java

if %errorlevel% neq 0 (
    echo 编译失败！请检查Java环境配置。
    pause
    exit /b 1
)

echo 编译成功！
echo.

echo 开始加密数据库中的密码...
echo.

REM 运行密码加密工具
java -cp ".;mysql-connector-j-8.0.33.jar" encrypt_now

echo.
echo 加密完成！
echo.

pause
