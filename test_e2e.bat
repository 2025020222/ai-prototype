@echo off
chcp 65001 >nul
echo.
echo ╔══════════════════════════════════════════════╗
echo ║     B 端账号管理 - 端到端功能测试报告       ║
echo ╚══════════════════════════════════════════════╝
echo.

echo ┌──────────────────────────────────────────────┐
echo │ 一、管理员登录（正常场景）                    │
echo └──────────────────────────────────────────────┘
echo.
echo [TC-01] 正常登录 admin/admin123
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"admin123\"}"
echo.
echo.

echo [TC-02] 错误密码
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"wrong\"}"
echo.
echo.

echo [TC-03] 不存在的账号
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"nobody\",\"password\":\"admin123\"}"
echo.
echo.

echo [TC-04] 账号为空
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"\",\"password\":\"admin123\"}"
echo.
echo.

echo [TC-05] 密码为空
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"\"}"
echo.
echo.

echo ┌──────────────────────────────────────────────┐
echo │ 二、认证拦截（无 Token 访问受保护接口）       │
echo └──────────────────────────────────────────────┘
echo.
echo [TC-06] 无 Token 访问获取管理员信息
curl.exe -s "http://localhost:8080/api/admin/user/current"
echo.
echo.

echo [TC-07] 无 Token 修改密码
curl.exe -s -X POST "http://localhost:8080/api/admin/user/change-password" -H "Content-Type: application/json" -d "{\"oldPassword\":\"a\",\"newPassword\":\"Abc12345\",\"confirmPassword\":\"Abc12345\"}"
echo.
echo.

echo ┌──────────────────────────────────────────────┐
echo │ 三、修改密码                                   │
echo └──────────────────────────────────────────────┘
echo.
echo [TC-08] 先登录获取 Token...

REM 登录
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"admin123\"}" > %TEMP%\tk.txt
for /f "tokens=*" %%i in ('powershell -Command "$j=Get-Content %TEMP%\tk.txt | ConvertFrom-Json; echo $j.data.token"') do set TK=%%i

echo [TC-08] 修改密码 - 原密码错误
curl.exe -s -X POST "http://localhost:8080/api/admin/user/change-password" -H "Content-Type: application/json" -H "Authorization: Bearer %TK%" -d "{\"oldPassword\":\"WrongOld\",\"newPassword\":\"NewPwd123\",\"confirmPassword\":\"NewPwd123\"}"
echo.
echo.

echo [TC-09] 修改密码 - 两次密码不一致
curl.exe -s -X POST "http://localhost:8080/api/admin/user/change-password" -H "Content-Type: application/json" -H "Authorization: Bearer %TK%" -d "{\"oldPassword\":\"admin123\",\"newPassword\":\"Abc12345\",\"confirmPassword\":\"Abc54321\"}"
echo.
echo.

echo [TC-10] 修改密码 - 密码强度不足
curl.exe -s -X POST "http://localhost:8080/api/admin/user/change-password" -H "Content-Type: application/json" -H "Authorization: Bearer %TK%" -d "{\"oldPassword\":\"admin123\",\"newPassword\":\"123456\",\"confirmPassword\":\"123456\"}"
echo.
echo.

echo [TC-11] 修改密码 - 正常 (admin123 -> TestPass1)
curl.exe -s -X POST "http://localhost:8080/api/admin/user/change-password" -H "Content-Type: application/json" -H "Authorization: Bearer %TK%" -d "{\"oldPassword\":\"admin123\",\"newPassword\":\"TestPass1\",\"confirmPassword\":\"TestPass1\"}"
echo.
echo.

echo [TC-12] 获取当前管理员信息
curl.exe -s "http://localhost:8080/api/admin/user/current" -H "Authorization: Bearer %TK%"
echo.
echo.

echo ┌──────────────────────────────────────────────┐
echo │ 四、改回原密码 + 验证                          │
echo └──────────────────────────────────────────────┘
echo.
echo [TC-13] 用新密码登录
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"TestPass1\"}" > %TEMP%\tk2.txt
for /f "tokens=*" %%i in ('powershell -Command "$j=Get-Content %TEMP%\tk2.txt | ConvertFrom-Json; echo $j.data.token"') do set TK2=%%i

echo [TC-13] 改回 admin123
curl.exe -s -X POST "http://localhost:8080/api/admin/user/change-password" -H "Content-Type: application/json" -H "Authorization: Bearer !TK2!" -d "{\"oldPassword\":\"TestPass1\",\"newPassword\":\"admin123\",\"confirmPassword\":\"admin123\"}"
echo.
echo.

echo [TC-14] admin123 再次登录
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"admin123\"}"
echo.
echo.

echo ┌──────────────────────────────────────────────┐
echo │ 五、锁定机制验证（5次失败锁定）                │
echo └──────────────────────────────────────────────┘
for /L %%n in (1,1,5) do (
    echo [TC-1%%n] 第 %%n 次错误密码
    curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"wrong%%n\"}"
    echo.
)
echo.
echo [TC-20] 锁定后正确密码也被拒绝
curl.exe -s -X POST "http://localhost:8080/api/admin/user/login" -H "Content-Type: application/json" -d "{\"account\":\"admin\",\"password\":\"admin123\"}"
echo.
echo.

echo ╔══════════════════════════════════════════════╗
echo ║           所有 E2E 测试完成！                 ║
echo ╚══════════════════════════════════════════════╝
