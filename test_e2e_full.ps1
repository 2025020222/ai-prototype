# ============================================================
# Linxian Full E2E Acceptance Test (v3 - Robust)
# ============================================================
$base = "http://localhost:8080/api"
$passed = 0
$failed = 0
$ts = Get-Date -Format "MMddHHmm"
$anon = @{ "Content-Type" = "application/json" }

function Test-Case {
    param($module, $name, $expectedCode, [ScriptBlock]$script)
    try {
        $result = & $script
        $code = if ($result.code) { $result.code } else { 0 }
        if ($expectedCode -contains $code -or $code -eq $expectedCode) {
            Write-Host "  [PASS] $module > $name" -ForegroundColor Green
            $global:passed++
        } else {
            Write-Host "  [FAIL] $module > $name (exp=$expectedCode act=$code $($result.message))" -ForegroundColor Red
            $global:failed++
        }
    } catch {
        Write-Host "  [FAIL] $module > $name ($($_.Exception.Message))" -ForegroundColor Red
        $global:failed++
    }
}

# Reset admin account via temp SQL file (avoids PowerShell $ substitution issues)
$resetSql = "$env:TEMP\reset_admin_e2e.sql"
@'
UPDATE t_user SET login_fail_count=0, locked_until=NULL, password='$2a$10$P0gPfnkeCfi0N6fcEfZbGOgetU86THFoo9M29v7.SvaiDZ/mQMAO.', status=1 WHERE account='admin';
'@ | Out-File -FilePath $resetSql -Encoding ascii
$mysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
try { Get-Content $resetSql | & $mysqlExe -uroot -p"Csai@5936" linxian 2>$null } catch {}
Remove-Item $resetSql -ErrorAction SilentlyContinue


Write-Host "`n============================================================" -ForegroundColor Cyan
Write-Host "  Linxian Full E2E Acceptance Test v3" -ForegroundColor Cyan
Write-Host "  Timestamp: $ts" -ForegroundColor Cyan
Write-Host "============================================================`n" -ForegroundColor Cyan

# ===== Module 1: Consumer Register/Login (PRD 5.1) =====
Write-Host "===== Module 1: Register/Login =====" -ForegroundColor Cyan
$uname = "u_$ts"

Test-Case "1.1" "Register new user" @(200, 0) {
    $body = @{ account=$uname; password="Test123456"; confirmPassword="Test123456" } | ConvertTo-Json
    $resp = Invoke-RestMethod -Uri "$base/user/register" -Method Post -Body $body -Headers $anon
    $script:userHeaders = @{ "Authorization" = "Bearer $($resp.data.token)"; "Content-Type" = "application/json" }
    $resp
}

Test-Case "1.2" "Duplicate register rejected" 400 {
    try { Invoke-RestMethod -Uri "$base/user/register" -Method Post -Body (@{ account=$uname; password="Test123456"; confirmPassword="Test123456" } | ConvertTo-Json) -Headers $anon } catch { [PSCustomObject]@{ code = 400 } }
}

Test-Case "1.3" "Mismatched passwords rejected" 400 {
    try { Invoke-RestMethod -Uri "$base/user/register" -Method Post -Body (@{ account="u2_$ts"; password="Test123456"; confirmPassword="654321" } | ConvertTo-Json) -Headers $anon } catch { [PSCustomObject]@{ code = 400 } }
}

Test-Case "1.4" "Login correct password" @(200, 0) {
    Invoke-RestMethod -Uri "$base/user/login" -Method Post -Body (@{ account=$uname; password="Test123456" } | ConvertTo-Json) -Headers $anon
}

Test-Case "1.5" "Login wrong password rejected" 400 {
    try { Invoke-RestMethod -Uri "$base/user/login" -Method Post -Body (@{ account=$uname; password="Wrong999" } | ConvertTo-Json) -Headers $anon } catch { [PSCustomObject]@{ code = 400 } }
}

Test-Case "1.6" "Get profile" @(200, 0) {
    Invoke-RestMethod -Uri "$base/user/profile" -Headers $script:userHeaders
}

Test-Case "1.7" "Update profile" @(200, 0) {
    Invoke-RestMethod -Uri "$base/user/profile" -Method Put -Body (@{ nickname="E2E_Tester"; gender=1 } | ConvertTo-Json) -Headers $script:userHeaders
}

Test-Case "1.8" "Bind real name" @(200, 0) {
    Invoke-RestMethod -Uri "$base/user/bind" -Method Put -Body (@{ type="realName"; value="TestUser" } | ConvertTo-Json) -Headers $script:userHeaders
}

Test-Case "1.9" "Bind phone" @(200, 0) {
    Invoke-RestMethod -Uri "$base/user/bind" -Method Put -Body (@{ type="phone"; value="13900139000" } | ConvertTo-Json) -Headers $script:userHeaders
}

Test-Case "1.10" "Validate login state" @(200, 0) {
    Invoke-RestMethod -Uri "$base/user/check" -Headers $script:userHeaders
}

# ===== Module 2: Home & Categories (PRD 5.2) =====
Write-Host "`n===== Module 2: Home & Categories =====" -ForegroundColor Cyan

Test-Case "2.1" "Home data (banners+cats+products)" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/home/index" -Headers $anon
    if ($r.data.banners.Count -gt 0 -and $r.data.categories.Count -gt 0 -and $r.data.products.Count -gt 0) { @{code=200} } else { @{code=500} }
}

Test-Case "2.2" "List all products" @(200, 0) { Invoke-RestMethod -Uri "$base/product/list?page=1&size=5" -Headers $anon }

Test-Case "2.3" "Filter by category" @(200, 0) { Invoke-RestMethod -Uri "$base/product/list?categoryId=1&page=1&size=5" -Headers $anon }

Test-Case "2.4" "Hot ranking" @(200, 0) { Invoke-RestMethod -Uri "$base/product/hot?page=1&size=10" -Headers $anon }

# ===== Module 3: Product Detail & Favorites (PRD 5.3/5.6) =====
Write-Host "`n===== Module 3: Detail & Favorites =====" -ForegroundColor Cyan

Test-Case "3.1" "Product detail" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/product/detail?id=1" -Headers $anon
    $script:prodId = $r.data.id; $r
}

Test-Case "3.2" "Sold-out product detail" @(200, 0) { Invoke-RestMethod -Uri "$base/product/detail?id=4" -Headers $anon }

Test-Case "3.3" "Add favorite" @(200, 0) { Invoke-RestMethod -Uri "$base/favorite/add?productId=$($script:prodId)" -Method Post -Headers $script:userHeaders }

Test-Case "3.4" "Check favorited=true" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/favorite/check?productId=$($script:prodId)" -Headers $script:userHeaders
    if ($r.data.isFavorited) { @{code=200} } else { @{code=500} }
}

Test-Case "3.5" "List favorites" @(200, 0) { Invoke-RestMethod -Uri "$base/favorite/list" -Headers $script:userHeaders }

Test-Case "3.6" "Remove favorite" @(200, 0) { Invoke-RestMethod -Uri "$base/favorite/remove?productId=$($script:prodId)" -Method Post -Headers $script:userHeaders }

Test-Case "3.7" "Check favorited=false" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/favorite/check?productId=$($script:prodId)" -Headers $script:userHeaders
    if (-not $r.data.isFavorited) { @{code=200} } else { @{code=500} }
}

# ===== Module 4: Two-Phase Order & Payment (PRD 5.4) =====
Write-Host "`n===== Module 4: Order & Payment =====" -ForegroundColor Cyan

# Phase 1: Create delivery order
Test-Case "4.1" "Create order (delivery)" @(200, 0) {
    $body = @{ productId=$script:prodId; quantity=1; deliveryType="delivery" } | ConvertTo-Json
    $r = Invoke-RestMethod -Uri "$base/order/create" -Method Post -Body $body -Headers $script:userHeaders
    $script:ordD_id = $r.data.id; $script:ordD_no = $r.data.orderNo
    if ($r.data.status -eq "pending" -and $r.data.expireTime) { @{code=200} } else { @{code=500} }
}

# Phase 2: Pay via wechat
Test-Case "4.2" "Pay via wechat" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/order/$($script:ordD_id)/pay" -Method Post -Body (@{ payMethod="wechat" } | ConvertTo-Json) -Headers $script:userHeaders
    if ($r.data.status -eq "paid") { @{code=200} } else { @{code=500; message="Not paid"} }
}

# Create pickup order + pay
Test-Case "4.3" "Create & pay pickup order" @(200, 0) {
    $products = Invoke-RestMethod -Uri "$base/product/list?page=1&size=20" -Headers $anon
    $p = $products.data.records | Where-Object { $_.stock -gt 0 -and $_.id -ne $script:prodId } | Select-Object -First 1
    $body = @{ productId=$p.id; quantity=1; deliveryType="pickup" } | ConvertTo-Json
    $resp = Invoke-RestMethod -Uri "$base/order/create" -Method Post -Body $body -Headers $script:userHeaders
    $script:ordP = Invoke-RestMethod -Uri "$base/order/$($resp.data.id)/pay" -Method Post -Body (@{ payMethod="wechat" } | ConvertTo-Json) -Headers $script:userHeaders
    @{code=200}
}

# Create order for cancel test
Test-Case "4.4" "Create cancel-test order" @(200, 0) {
    $p = (Invoke-RestMethod -Uri "$base/product/list?page=1&size=20" -Headers $anon).data.records | Where-Object { $_.stock -gt 0 } | Select-Object -First 1
    $body = @{ productId=$p.id; quantity=1; deliveryType="delivery" } | ConvertTo-Json
    $r = Invoke-RestMethod -Uri "$base/order/create" -Method Post -Body $body -Headers $script:userHeaders
    $script:ordC_id = $r.data.id; @{code=200}
}

# ===== Module 5: Order Management (PRD 5.5) =====
Write-Host "`n===== Module 5: Order Management =====" -ForegroundColor Cyan

Test-Case "5.1" "List all orders" @(200, 0) { Invoke-RestMethod -Uri "$base/order/list?page=1&size=20" -Headers $script:userHeaders }
Test-Case "5.2" "Filter pending" @(200, 0) { Invoke-RestMethod -Uri "$base/order/list?status=pending&page=1&size=10" -Headers $script:userHeaders }
Test-Case "5.3" "Filter paid multi-status" @(200, 0) { Invoke-RestMethod -Uri "$base/order/list?status=paid,shipped,completed&page=1&size=10" -Headers $script:userHeaders }
Test-Case "5.4" "Order detail" @(200, 0) { Invoke-RestMethod -Uri "$base/order/$($script:ordD_id)" -Headers $script:userHeaders }

Test-Case "5.5" "Cancel pending order" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/order/$($script:ordC_id)/cancel" -Method Post -Headers $script:userHeaders
    if ($r.data.status -eq "cancelled") { @{code=200} } else { @{code=500} }
}

Test-Case "5.6" "Cancel again rejected" 400 {
    try { Invoke-RestMethod -Uri "$base/order/$($script:ordC_id)/cancel" -Method Post -Headers $script:userHeaders } catch { [PSCustomObject]@{ code = 400 } }
}

# ===== Module 6: Admin Login (PRD 5.10) =====
Write-Host "`n===== Module 6: Admin Login =====" -ForegroundColor Cyan

Test-Case "6.1" "Admin login" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/admin/user/login" -Method Post -Body (@{ account="admin"; password="admin123" } | ConvertTo-Json) -Headers $anon
    $script:adminHeaders = @{ "Authorization" = "Bearer $($r.data.token)"; "Content-Type" = "application/json" }
    $r
}

Test-Case "6.2" "Login wrong pwd rejected" 400 { try { Invoke-RestMethod -Uri "$base/admin/user/login" -Method Post -Body (@{ account="admin"; password="wrong" } | ConvertTo-Json) -Headers $anon } catch { [PSCustomObject]@{ code = 400 } } }

Test-Case "6.3" "Get admin info" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/user/current" -Headers $script:adminHeaders }

Test-Case "6.4" "Change password" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/user/change-password" -Method Post -Body (@{ oldPassword="admin123"; newPassword="Admin999"; confirmPassword="Admin999" } | ConvertTo-Json) -Headers $script:adminHeaders }

# ===== Module 7: Admin Product Management (PRD 5.7) =====
Write-Host "`n===== Module 7: Admin Products =====" -ForegroundColor Cyan

Test-Case "7.1" "List products" @(200, 0) { $r = Invoke-RestMethod -Uri "$base/admin/product/list?page=1&size=10" -Headers $script:adminHeaders; $script:adminProdId = $r.data.records[0].id; $r }
Test-Case "7.2" "Search by keyword" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/product/list?keyword=Fruit&page=1&size=5" -Headers $script:adminHeaders }
Test-Case "7.3" "Filter by category" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/product/list?categoryId=1&page=1&size=5" -Headers $script:adminHeaders }
Test-Case "7.4" "Category options" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/product/category-options" -Headers $script:adminHeaders }

Test-Case "7.5" "Create product" @(200, 0) {
    $body = '{"name":"E2E-Test-Kiwi","categoryId":1,"description":"E2E test","price":19.90,"stock":100,"weight":2.5,"unit":"kg","mainImage":"https://via.placeholder.com/300","images":"[\"https://via.placeholder.com/300\"]","detail":"<p>Test</p>","sortOrder":99,"status":1}'
    $r = Invoke-RestMethod -Uri "$base/admin/product/create" -Method Post -Body $body -Headers $script:adminHeaders
    $script:newPid = $r.data.id; $r
}

Test-Case "7.6" "Edit product" @(200, 0) {
    Invoke-RestMethod -Uri "$base/admin/product/update" -Method Put -Body "{`"productId`":$($script:newPid),`"name`":`"E2E-Kiwi-Upd`",`"categoryId`":1,`"price`":25.90,`"stock`":80,`"weight`":2.5,`"unit`":`"kg`",`"mainImage`":`"https://via.placeholder.com/300`"}" -Headers $script:adminHeaders
}

Test-Case "7.7" "Toggle off-shelf" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/product/toggle?productId=$($script:newPid)&status=0" -Method Put -Headers $script:adminHeaders }
Test-Case "7.8" "Toggle on-shelf" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/product/toggle?productId=$($script:newPid)&status=1" -Method Put -Headers $script:adminHeaders }
Test-Case "7.9" "Update sort" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/product/sort?productId=$($script:newPid)&sortOrder=5" -Method Put -Headers $script:adminHeaders }
Test-Case "7.10" "Update virtual sales" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/product/virtual-sales?productId=$($script:newPid)&virtualSales=999" -Method Put -Headers $script:adminHeaders }
Test-Case "7.11" "Check deletable" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/product/check-deletable?productId=$($script:newPid)" -Headers $script:adminHeaders }
Test-Case "7.12" "Delete product" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/product/delete?productId=$($script:newPid)" -Method Post -Headers $script:adminHeaders }

Test-Case "7.13" "Delete w/ orders rejected" 400 { try { Invoke-RestMethod -Uri "$base/admin/product/delete?productId=$($script:prodId)" -Method Post -Headers $script:adminHeaders } catch { [PSCustomObject]@{ code = 400 } } }

# ===== Module 8: Admin Categories (PRD 5.8) =====
Write-Host "`n===== Module 8: Admin Categories =====" -ForegroundColor Cyan

Test-Case "8.1" "List categories" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/category/list" -Headers $script:adminHeaders }

Test-Case "8.2" "Create category" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/admin/category/create" -Method Post -Body '{"name":"E2E-Test-Cat","isShow":1,"icon":"Test","sortOrder":99,"description":"E2E"}' -Headers $script:adminHeaders
    $script:newCid = $r.data.id; $r
}

Test-Case "8.3" "Edit category" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/category/update" -Method Put -Body "{`"id`":$($script:newCid),`"name`":`"E2E-Cat-Upd`",`"isShow`":1,`"sortOrder`":50}" -Headers $script:adminHeaders }
Test-Case "8.4" "Toggle show" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/category/toggle-show?categoryId=$($script:newCid)&isShow=1" -Method Put -Headers $script:adminHeaders }
Test-Case "8.5" "Toggle hide" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/category/toggle-show?categoryId=$($script:newCid)&isShow=0" -Method Put -Headers $script:adminHeaders }
Test-Case "8.6" "Update sort" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/category/sort?categoryId=$($script:newCid)&sortOrder=99" -Method Put -Headers $script:adminHeaders }
Test-Case "8.7" "Check deletable" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/category/check-deletable?categoryId=$($script:newCid)" -Headers $script:adminHeaders }
Test-Case "8.8" "Delete category" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/category/delete?categoryId=$($script:newCid)" -Method Post -Headers $script:adminHeaders }
Test-Case "8.9" "Delete cat w/ products rejected" 400 { try { Invoke-RestMethod -Uri "$base/admin/category/delete?categoryId=1" -Method Post -Headers $script:adminHeaders } catch { [PSCustomObject]@{ code = 400 } } }

# ===== Module 9: Admin Orders (PRD 5.9) =====
Write-Host "`n===== Module 9: Admin Orders =====" -ForegroundColor Cyan

Test-Case "9.1" "List all orders" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/order/list?page=1&size=20" -Headers $script:adminHeaders }
Test-Case "9.2" "Filter by paid status" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/order/list?status=paid&page=1&size=10" -Headers $script:adminHeaders }
Test-Case "9.3" "Filter by pickup" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/order/list?deliveryType=pickup&page=1&size=10" -Headers $script:adminHeaders }
Test-Case "9.4" "Search orderNo" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/order/list?keyword=$($script:ordD_no.Substring(0,6))&page=1&size=10" -Headers $script:adminHeaders }
Test-Case "9.5" "Order detail" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/order/detail?orderId=$($script:ordP.data.id)" -Headers $script:adminHeaders }
Test-Case "9.6" "Verify pickup order" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/order/verify?orderId=$($script:ordP.data.id)" -Method Post -Headers $script:adminHeaders }
Test-Case "9.7" "Duplicate verify rejected" 400 { try { Invoke-RestMethod -Uri "$base/admin/order/verify?orderId=$($script:ordP.data.id)" -Method Post -Headers $script:adminHeaders } catch { [PSCustomObject]@{ code = 400 } } }

Test-Case "9.8" "Ship delivery order" @(200, 0) {
    Invoke-RestMethod -Uri "$base/admin/order/ship" -Method Put -Body "{`"orderId`":$($script:ordD_id),`"logisticsCompany`":`"SF Express`",`"logisticsNo`":`"SF1234567890`"}" -Headers $script:adminHeaders
}

Test-Case "9.9" "Status options" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/order/status-options" -Headers $script:adminHeaders }

# ===== Module 10: Cross-Validation =====
Write-Host "`n===== Module 10: Cross-Validation =====" -ForegroundColor Cyan

Test-Case "10.1" "C: Confirm receipt" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/order/$($script:ordD_id)/confirm" -Method Post -Headers $script:userHeaders
    if ($r.data.status -eq "completed") { @{code=200} } else { @{code=500; message="Status:$($r.data.status)"} }
}

# Refund flow
Test-Case "10.2" "Create refund-test order+pay" @(200, 0) {
    $p = (Invoke-RestMethod -Uri "$base/product/list?page=1&size=20" -Headers $anon).data.records | Where-Object { $_.stock -gt 0 } | Select-Object -First 1
    $script:refundPid = $p.id
    $script:refundStockBefore = $p.stock
    $body = @{ productId=$p.id; quantity=1; deliveryType="delivery" } | ConvertTo-Json
    $resp = Invoke-RestMethod -Uri "$base/order/create" -Method Post -Body $body -Headers $script:userHeaders
    $script:refundO = Invoke-RestMethod -Uri "$base/order/$($resp.data.id)/pay" -Method Post -Body (@{ payMethod="wechat" } | ConvertTo-Json) -Headers $script:userHeaders
    @{code=200}
}

Test-Case "10.3" "C: Request refund" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/order/$($script:refundO.data.id)/refund?reason=QualityIssue" -Method Post -Headers $script:userHeaders
    if ($r.data.status -eq "refunding") { @{code=200} } else { @{code=500} }
}

Test-Case "10.4" "B: Approve refund" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/order/refund/approve?orderId=$($script:refundO.data.id)" -Method Post -Headers $script:adminHeaders }

Test-Case "10.5" "B: Status is refunded" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/admin/order/detail?orderId=$($script:refundO.data.id)" -Headers $script:adminHeaders
    if ($r.data.status -eq "refunded") { @{code=200} } else { @{code=500; message="Not refunded"} }
}

Test-Case "10.6" "Verify stock released after refund" @(200, 0) {
    $r = Invoke-RestMethod -Uri "$base/product/detail?id=$($script:refundPid)" -Headers $anon
    if ($r.data.stock -eq $script:refundStockBefore) { @{code=200} } else { @{code=500; message="Stock not released: expected=$($script:refundStockBefore) got=$($r.data.stock)"} }
}

Test-Case "10.7" "B: Soft delete completed order" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/order/delete?orderId=$($script:ordD_id)" -Method Put -Headers $script:adminHeaders }
Test-Case "10.8" "B: Soft delete refunded order" @(200, 0) { Invoke-RestMethod -Uri "$base/admin/order/delete?orderId=$($script:refundO.data.id)" -Method Put -Headers $script:adminHeaders }

# ===== Summary =====
Write-Host "`n============================================================" -ForegroundColor Cyan
Write-Host "  TEST COMPLETE!" -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "  [PASS] $passed" -ForegroundColor Green
if ($failed -gt 0) { Write-Host "  [FAIL] $failed" -ForegroundColor Red } else { Write-Host "  [FAIL] 0" -ForegroundColor Green }
Write-Host "  Total: $($passed + $failed)" -ForegroundColor White
Write-Host ""
