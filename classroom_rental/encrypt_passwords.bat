@echo off
chcp 65001 > nul
echo 立即加密数据库密码为MD5格式
echo ============================
echo.

echo 正在编译加密工具...
javac -cp "mysql-connector-j-8.0.33.jar" encrypt_passwords_now.java

if %errorlevel% neq 0 (
    echo 编译失败！请检查Java环境配置。
    pause
    exit /b 1
)

echo 编译成功！
echo.

echo 警告：此操作将把数据库中的明文密码加密为MD5格式！
echo 加密后，用户仍可使用原密码登录（系统会自动验证）
echo.

set /p confirm="确认继续加密密码？(y/N): "
if /i not "%confirm%"=="y" (
    echo 操作已取消
    pause
    exit /b 0
)

echo.
echo 开始加密密码...
echo.

REM 运行密码加密工具
java -cp ".;mysql-connector-j-8.0.33.jar" encrypt_passwords_now

echo.
echo 密码加密完成！
echo 现在可以启动系统测试登录功能
echo.

pause
