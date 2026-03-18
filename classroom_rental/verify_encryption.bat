@echo off
chcp 65001 > nul
echo 验证密码加密结果
echo ================
echo.

echo 正在编译验证工具...
javac -cp "mysql-connector-j-8.0.33.jar" verify_encryption.java

if %errorlevel% neq 0 (
    echo 编译失败！请检查Java环境配置。
    pause
    exit /b 1
)

echo 编译成功！
echo.

echo 检查数据库中的密码加密状态...
echo.

REM 运行密码验证工具
java -cp ".;mysql-connector-j-8.0.33.jar" verify_encryption

echo.
echo 验证完成！
echo.

pause
