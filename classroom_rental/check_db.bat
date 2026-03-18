@echo off
echo Checking Database for Reservation Records
echo.

echo 1. Compiling database check tool
javac -cp ".;mysql-connector-j-8.0.33.jar" check_database.java
if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo 2. Compilation successful
echo.

echo 3. Checking database records
echo.
java -cp ".;mysql-connector-j-8.0.33.jar" check_database
echo.

echo 4. Check completed
echo.
echo If you see "没有状态为'已通过'的预约记录", then:
echo - The automatic status update won't work because there are no records to update
echo - You need to create some reservations first and set their status to 1 (已通过)
echo.
pause
