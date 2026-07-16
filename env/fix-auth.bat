@echo off
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -pCsai@5936 -e "ALTER USER 'csai'@'localhost' IDENTIFIED WITH mysql_native_password BY 'Csai@5936'; FLUSH PRIVILEGES;"
echo Done
