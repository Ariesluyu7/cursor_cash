# API测试脚本
# 测试所有后端API并记录结果

$baseUrl = "http://localhost:8081"
$results = @()

# 测试结果记录函数
function Record-TestResult {
    param(
        [string]$TestName,
        [string]$Method,
        [string]$Url,
        [string]$Status,
        [string]$Response,
        [string]$Error
    )
    
    $result = @{
        TestName = $TestName
        Method = $Method
        Url = $Url
        Status = $Status
        Response = $Response
        Error = $Error
        Timestamp = Get-Date
    }
    
    $script:results += $result
    Write-Host "✅ $TestName - $Status" -ForegroundColor Green
    if ($Error) {
        Write-Host "❌ Error: $Error" -ForegroundColor Red
    }
}

# 1. 测试用户注册
Write-Host "`n=== 测试用户注册 ===" -ForegroundColor Yellow
try {
    $registerBody = @{
        username = "testuser001"
        password = "password123"
        realName = "测试用户001"
        email = "testuser001@example.com"
        phone = "13800138001"
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "$baseUrl/api/users/register" -Method POST -Body $registerBody -ContentType "application/json"
    Record-TestResult -TestName "用户注册" -Method "POST" -Url "/api/users/register" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
} catch {
    Record-TestResult -TestName "用户注册" -Method "POST" -Url "/api/users/register" -Status "FAILED" -Error $_.Exception.Message
}

# 2. 测试用户登录
Write-Host "`n=== 测试用户登录 ===" -ForegroundColor Yellow
try {
    $loginBody = @{
        username = "testuser001"
        password = "password123"
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method POST -Body $loginBody -ContentType "application/json"
    $token = $response.data.token
    Record-TestResult -TestName "用户登录" -Method "POST" -Url "/api/auth/login" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
} catch {
    Record-TestResult -TestName "用户登录" -Method "POST" -Url "/api/auth/login" -Status "FAILED" -Error $_.Exception.Message
    $token = $null
}

# 3. 测试获取当前用户信息
Write-Host "`n=== 测试获取当前用户信息 ===" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/users/profile" -Method GET -Headers $headers
        Record-TestResult -TestName "获取用户信息" -Method "GET" -Url "/api/users/profile" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
    } catch {
        Record-TestResult -TestName "获取用户信息" -Method "GET" -Url "/api/users/profile" -Status "FAILED" -Error $_.Exception.Message
    }
} else {
    Record-TestResult -TestName "获取用户信息" -Method "GET" -Url "/api/users/profile" -Status "SKIPPED" -Error "No token available"
}

# 4. 测试更新用户信息
Write-Host "`n=== 测试更新用户信息 ===" -ForegroundColor Yellow
if ($token) {
    try {
        $updateBody = @{
            realName = "更新后的测试用户001"
            email = "updated001@example.com"
            phone = "13800138002"
        } | ConvertTo-Json
        
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/users/profile" -Method PUT -Body $updateBody -ContentType "application/json" -Headers $headers
        Record-TestResult -TestName "更新用户信息" -Method "PUT" -Url "/api/users/profile" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
    } catch {
        Record-TestResult -TestName "更新用户信息" -Method "PUT" -Url "/api/users/profile" -Status "FAILED" -Error $_.Exception.Message
    }
} else {
    Record-TestResult -TestName "更新用户信息" -Method "PUT" -Url "/api/users/profile" -Status "SKIPPED" -Error "No token available"
}

# 5. 测试修改密码
Write-Host "`n=== 测试修改密码 ===" -ForegroundColor Yellow
if ($token) {
    try {
        $changePasswordBody = @{
            oldPassword = "password123"
            newPassword = "newpassword123"
        } | ConvertTo-Json
        
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/users/change-password" -Method PUT -Body $changePasswordBody -ContentType "application/json" -Headers $headers
        Record-TestResult -TestName "修改密码" -Method "PUT" -Url "/api/users/change-password" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
    } catch {
        Record-TestResult -TestName "修改密码" -Method "PUT" -Url "/api/users/change-password" -Status "FAILED" -Error $_.Exception.Message
    }
} else {
    Record-TestResult -TestName "修改密码" -Method "PUT" -Url "/api/users/change-password" -Status "SKIPPED" -Error "No token available"
}

# 6. 测试用新密码登录
Write-Host "`n=== 测试用新密码登录 ===" -ForegroundColor Yellow
try {
    $loginBody = @{
        username = "testuser001"
        password = "newpassword123"
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method POST -Body $loginBody -ContentType "application/json"
    $token = $response.data.token
    Record-TestResult -TestName "新密码登录" -Method "POST" -Url "/api/auth/login" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
} catch {
    Record-TestResult -TestName "新密码登录" -Method "POST" -Url "/api/auth/login" -Status "FAILED" -Error $_.Exception.Message
    $token = $null
}

# 7. 测试获取会计科目列表
Write-Host "`n=== 测试获取会计科目列表 ===" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/accounting-subjects" -Method GET -Headers $headers
        Record-TestResult -TestName "获取会计科目列表" -Method "GET" -Url "/api/accounting-subjects" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
    } catch {
        Record-TestResult -TestName "获取会计科目列表" -Method "GET" -Url "/api/accounting-subjects" -Status "FAILED" -Error $_.Exception.Message
    }
} else {
    Record-TestResult -TestName "获取会计科目列表" -Method "GET" -Url "/api/accounting-subjects" -Status "SKIPPED" -Error "No token available"
}

# 8. 测试获取根科目
Write-Host "`n=== 测试获取根科目 ===" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/accounting-subjects/root" -Method GET -Headers $headers
        Record-TestResult -TestName "获取根科目" -Method "GET" -Url "/api/accounting-subjects/root" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
    } catch {
        Record-TestResult -TestName "获取根科目" -Method "GET" -Url "/api/accounting-subjects/root" -Status "FAILED" -Error $_.Exception.Message
    }
} else {
    Record-TestResult -TestName "获取根科目" -Method "GET" -Url "/api/accounting-subjects/root" -Status "SKIPPED" -Error "No token available"
}

# 9. 测试生成凭证编号
Write-Host "`n=== 测试生成凭证编号 ===" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/vouchers/generate-voucher-no" -Method GET -Headers $headers
        Record-TestResult -TestName "生成凭证编号" -Method "GET" -Url "/api/vouchers/generate-voucher-no" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
    } catch {
        Record-TestResult -TestName "生成凭证编号" -Method "GET" -Url "/api/vouchers/generate-voucher-no" -Status "FAILED" -Error $_.Exception.Message
    }
} else {
    Record-TestResult -TestName "生成凭证编号" -Method "GET" -Url "/api/vouchers/generate-voucher-no" -Status "SKIPPED" -Error "No token available"
}

# 10. 测试创建凭证
Write-Host "`n=== 测试创建凭证 ===" -ForegroundColor Yellow
if ($token) {
    try {
        $voucherBody = @{
            voucherNo = "PZ20250115001"
            voucherDate = "2025-01-15"
            summary = "测试凭证-收到客户付款"
            details = @(
                @{
                    accountingSubjectId = 1
                    debitAmount = 10000.00
                    creditAmount = 0.00
                    summary = "收到现金"
                },
                @{
                    accountingSubjectId = 2
                    debitAmount = 0.00
                    creditAmount = 10000.00
                    summary = "主营业务收入"
                }
            )
        } | ConvertTo-Json -Depth 10
        
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/vouchers" -Method POST -Body $voucherBody -ContentType "application/json" -Headers $headers
        Record-TestResult -TestName "创建凭证" -Method "POST" -Url "/api/vouchers" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
    } catch {
        Record-TestResult -TestName "创建凭证" -Method "POST" -Url "/api/vouchers" -Status "FAILED" -Error $_.Exception.Message
    }
} else {
    Record-TestResult -TestName "创建凭证" -Method "POST" -Url "/api/vouchers" -Status "SKIPPED" -Error "No token available"
}

# 11. 测试获取凭证列表
Write-Host "`n=== 测试获取凭证列表 ===" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/vouchers" -Method GET -Headers $headers
        Record-TestResult -TestName "获取凭证列表" -Method "GET" -Url "/api/vouchers" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
    } catch {
        Record-TestResult -TestName "获取凭证列表" -Method "GET" -Url "/api/vouchers" -Status "FAILED" -Error $_.Exception.Message
    }
} else {
    Record-TestResult -TestName "获取凭证列表" -Method "GET" -Url "/api/vouchers" -Status "SKIPPED" -Error "No token available"
}

# 12. 测试搜索凭证
Write-Host "`n=== 测试搜索凭证 ===" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/vouchers/search?page=0&size=10" -Method GET -Headers $headers
        Record-TestResult -TestName "搜索凭证" -Method "GET" -Url "/api/vouchers/search" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
    } catch {
        Record-TestResult -TestName "搜索凭证" -Method "GET" -Url "/api/vouchers/search" -Status "FAILED" -Error $_.Exception.Message
    }
} else {
    Record-TestResult -TestName "搜索凭证" -Method "GET" -Url "/api/vouchers/search" -Status "SKIPPED" -Error "No token available"
}

# 13. 测试用户统计
Write-Host "`n=== 测试用户统计 ===" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/users/statistics" -Method GET -Headers $headers
        Record-TestResult -TestName "用户统计" -Method "GET" -Url "/api/users/statistics" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
    } catch {
        Record-TestResult -TestName "用户统计" -Method "GET" -Url "/api/users/statistics" -Status "FAILED" -Error $_.Exception.Message
    }
} else {
    Record-TestResult -TestName "用户统计" -Method "GET" -Url "/api/users/statistics" -Status "SKIPPED" -Error "No token available"
}

# 14. 测试用户登出
Write-Host "`n=== 测试用户登出 ===" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/auth/logout" -Method POST -Headers $headers
        Record-TestResult -TestName "用户登出" -Method "POST" -Url "/api/auth/logout" -Status "SUCCESS" -Response ($response | ConvertTo-Json -Depth 10)
    } catch {
        Record-TestResult -TestName "用户登出" -Method "POST" -Url "/api/auth/logout" -Status "FAILED" -Error $_.Exception.Message
    }
} else {
    Record-TestResult -TestName "用户登出" -Method "POST" -Url "/api/auth/logout" -Status "SKIPPED" -Error "No token available"
}

# 输出测试结果摘要
Write-Host "`n=== 测试结果摘要 ===" -ForegroundColor Cyan
$successCount = ($results | Where-Object { $_.Status -eq "SUCCESS" }).Count
$failedCount = ($results | Where-Object { $_.Status -eq "FAILED" }).Count
$skippedCount = ($results | Where-Object { $_.Status -eq "SKIPPED" }).Count
$totalCount = $results.Count

Write-Host "总测试数: $totalCount" -ForegroundColor White
Write-Host "成功: $successCount" -ForegroundColor Green
Write-Host "失败: $failedCount" -ForegroundColor Red
Write-Host "跳过: $skippedCount" -ForegroundColor Yellow

# 显示失败的测试
$failedTests = $results | Where-Object { $_.Status -eq "FAILED" }
if ($failedTests.Count -gt 0) {
    Write-Host "`n=== 失败的测试 ===" -ForegroundColor Red
    foreach ($test in $failedTests) {
        Write-Host "❌ $($test.TestName): $($test.Error)" -ForegroundColor Red
    }
}

# 保存详细结果到文件
$results | ConvertTo-Json -Depth 10 | Out-File -FilePath "api_test_results_detailed.json" -Encoding UTF8
Write-Host "`n详细测试结果已保存到: api_test_results_detailed.json" -ForegroundColor Cyan

