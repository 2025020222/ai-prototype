@echo off
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -pCsai@5936 -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'Csai@5936'; FLUSH PRIVILEGES; SELECT user, host, plugin FROM mysql.user WHERE user='root';"
echo Done
