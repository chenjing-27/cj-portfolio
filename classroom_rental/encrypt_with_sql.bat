@echo off
chcp 65001 > nul
echo 使用SQL脚本加密数据库密码
echo ===========================
echo.

echo 此脚本将直接在数据库中执行密码加密
echo 使用MySQL的MD5函数将明文密码加密为32位MD5格式
echo.

echo 请确保：
echo 1. MySQL服务正在运行
echo 2. 数据库 classroom_rental 存在
echo 3. 用户表中有数据
echo.

set /p confirm="确认执行密码加密？(y/N): "
if /i not "%confirm%"=="y" (
    echo 操作已取消
    pause
    exit /b 0
)

echo.
echo 正在执行密码加密...
echo.

REM 执行SQL脚本
mysql -u root -p123456 classroom_rental < encrypt_passwords.sql

if %errorlevel% neq 0 (
    echo.
    echo 执行失败！可能的原因：
    echo 1. MySQL服务未启动
    echo 2. 数据库连接失败
    echo 3. 密码错误
    echo.
    echo 请手动执行以下SQL语句：
    echo.
    echo UPDATE student_info SET student_password = MD5(student_password) WHERE student_password IS NOT NULL AND LENGTH(student_password) != 32;
    echo UPDATE admin_info SET admin_password = MD5(admin_password) WHERE admin_password IS NOT NULL AND LENGTH(admin_password) != 32;
    echo.
) else (
    echo.
    echo 密码加密完成！
    echo 现在数据库中的密码已经加密为MD5格式
    echo 用户仍可使用原密码登录（系统会自动验证）
    echo.
)

pause
