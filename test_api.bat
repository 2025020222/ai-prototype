@echo off
chcp 65001 >nul
echo ========================================
echo   B 端账号管理 API 测试
echo ========================================
echo.

echo [TEST 1] 正常登录 (admin/admin123)
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"admin123\"}"
echo.
echo.

echo [TEST 2] 错误密码登录
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"wrongpassword\"}"
echo.
echo.

echo [TEST 3] 不存在的账号
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"nobody\",\"password\":\"admin123\"}"
echo.
echo.

echo [TEST 4] 账号为空
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"\",\"password\":\"admin123\"}"
echo.
echo.

echo [TEST 5] 密码为空
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"\"}"
echo.
echo.

echo [TEST 6] 无 Token 访问 /current
curl.exe -s "http://localhost:8080/api/admin/user/current"
echo.
echo.

echo [TEST 7] 无 Token 访问 /change-password
curl.exe -s -X POST "http://localhost:8080/api/admin/user/change-password" -H "Content-Type: application/json" -d "{\"oldPassword\":\"admin123\",\"newPassword\":\"NewPass123\",\"confirmPassword\":\"NewPass123\"}"
echo.
echo.

echo ========================================
echo   基础测试完成，接下来进行带 Token 测试
echo ========================================
