@echo off
chcp 65001 > nul
echo 快速升级密码为MD5格式
echo ====================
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

echo 警告：此操作将把所有明文密码升级为MD5加密格式！
echo 升级后，现有用户仍可使用原密码登录（向后兼容）
echo.

set /p confirm="确认继续升级密码？(y/N): "
if /i not "%confirm%"=="y" (
    echo 操作已取消
    pause
    exit /b 0
)

echo.
echo 开始升级密码...
echo.

REM 运行密码迁移工具
java -cp ".;mysql-connector-j-8.0.33.jar" -Dfile.encoding=UTF-8 util.PasswordMigrationTool

echo.
echo 密码升级完成！
echo 现在可以启动系统测试登录功能
echo.

pause
