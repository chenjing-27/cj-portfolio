@echo off
chcp 65001 > nul
java -cp ".;mysql-connector-j-8.0.33.jar" -Dfile.encoding=UTF-8 Main.Main
pause