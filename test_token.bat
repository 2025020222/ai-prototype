@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ==========================================
echo   带 Token 接口测试 + 锁定机制测试
echo ==========================================
echo.

REM ======== 1. 登录获取 Token ========
echo [TEST 8] 登录获取 Token
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"admin123\"}" > %TEMP%\login_result.txt
type %TEMP%\login_result.txt
echo.

REM 提取 token
for /f "tokens=*" %%i in ('powershell -Command "$j=Get-Content %TEMP%\login_result.txt | ConvertFrom-Json; echo $j.data.token"') do set TOKEN=%%i
echo Token: %TOKEN%
echo.

REM ======== 2. 获取当前管理员信息 ========
echo [TEST 9] 获取当前管理员信息
curl.exe -s "http://localhost:8080/api/admin/user/current" -H "Authorization: Bearer %TOKEN%"
echo.
echo.

REM ======== 3. 修改密码 - 正常流程 ========
echo [TEST 10] 修改密码 (正常)
curl.exe -s -X POST "http://localhost:8080/api/admin/user/change-password" -H "Content-Type: application/json" -H "Authorization: Bearer %TOKEN%" -d "{\"oldPassword\":\"admin123\",\"newPassword\":\"NewPass123\",\"confirmPassword\":\"NewPass123\"}"
echo.
echo.

REM ======== 4. 用新密码登录 ========
echo [TEST 11] 用新密码登录
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"NewPass123\"}"
echo.
echo.

REM ======== 5. 把密码改回 admin123 ========
echo [TEST 12] 重新登录获取新 Token 并改回原密码
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"NewPass123\"}" > %TEMP%\login2.txt

for /f "tokens=*" %%i in ('powershell -Command "$j=Get-Content %TEMP%\login2.txt | ConvertFrom-Json; echo $j.data.token"') do set TOKEN2=%%i

curl.exe -s -X POST "http://localhost:8080/api/admin/user/change-password" -H "Content-Type: application/json" -H "Authorization: Bearer !TOKEN2!" -d "{\"oldPassword\":\"NewPass123\",\"newPassword\":\"admin123\",\"confirmPassword\":\"admin123\"}"
echo.
echo.

REM ======== 6. 改回后重新登录验证 ========
echo [TEST 13] 改回 admin123 后重新登录
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"admin123\"}"
echo.
echo.

echo ==========================================
echo   带 Token 测试完成！
echo ==========================================
