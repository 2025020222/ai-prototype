@echo off
chcp 65001 >nul
echo ==========================================
echo   账号锁定机制测试
echo ==========================================
echo.

REM ======== 连续 5 次错误密码 ========
echo [LOCK-1] 第1次错误密码
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"wrong1\"}"
echo.
echo.

echo [LOCK-2] 第2次错误密码
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"wrong2\"}"
echo.
echo.

echo [LOCK-3] 第3次错误密码
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"wrong3\"}"
echo.
echo.

echo [LOCK-4] 第4次错误密码
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"wrong4\"}"
echo.
echo.

echo [LOCK-5] 第5次错误密码 (应触发锁定)
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"wrong5\"}"
echo.
echo.

echo [LOCK-6] 锁定后用正确密码登录 (应被拒绝)
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"admin123\"}"
echo.
echo.

echo ==========================================
echo   锁定机制测试完成！
echo ==========================================
