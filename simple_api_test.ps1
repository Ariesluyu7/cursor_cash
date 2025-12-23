# 简化的API测试脚本
$baseUrl = "http://localhost:8081"
$results = @()

Write-Host "开始API测试..." -ForegroundColor Green

# 1. 测试用户注册
Write-Host "`n1. 测试用户注册" -ForegroundColor Yellow
try {
    $body = @{
        username = "testuser001"
        password = "password123"
        realName = "测试用户001"
        email = "testuser001@example.com"
        phone = "13800138001"
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "$baseUrl/api/users/register" -Method POST -Body $body -ContentType "application/json"
    Write-Host "✅ 用户注册成功" -ForegroundColor Green
    Write-Host "响应: $($response | ConvertTo-Json -Depth 5)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ 用户注册失败: $($_.Exception.Message)" -ForegroundColor Red
}

# 2. 测试用户登录
Write-Host "`n2. 测试用户登录" -ForegroundColor Yellow
$token = $null
try {
    $body = @{
        username = "testuser001"
        password = "password123"
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method POST -Body $body -ContentType "application/json"
    $token = $response.data.token
    Write-Host "✅ 用户登录成功" -ForegroundColor Green
    Write-Host "Token: $token" -ForegroundColor Cyan
} catch {
    Write-Host "❌ 用户登录失败: $($_.Exception.Message)" -ForegroundColor Red
}

# 3. 测试获取用户信息
Write-Host "`n3. 测试获取用户信息" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/users/profile" -Method GET -Headers $headers
        Write-Host "✅ 获取用户信息成功" -ForegroundColor Green
        Write-Host "用户信息: $($response | ConvertTo-Json -Depth 5)" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 获取用户信息失败: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️ 跳过测试（无token）" -ForegroundColor Yellow
}

# 4. 测试更新用户信息
Write-Host "`n4. 测试更新用户信息" -ForegroundColor Yellow
if ($token) {
    try {
        $body = @{
            realName = "更新后的测试用户001"
            email = "updated001@example.com"
            phone = "13800138002"
        } | ConvertTo-Json
        
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/users/profile" -Method PUT -Body $body -ContentType "application/json" -Headers $headers
        Write-Host "✅ 更新用户信息成功" -ForegroundColor Green
        Write-Host "更新结果: $($response | ConvertTo-Json -Depth 5)" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 更新用户信息失败: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️ 跳过测试（无token）" -ForegroundColor Yellow
}

# 5. 测试修改密码
Write-Host "`n5. 测试修改密码" -ForegroundColor Yellow
if ($token) {
    try {
        $body = @{
            oldPassword = "password123"
            newPassword = "newpassword123"
        } | ConvertTo-Json
        
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/users/change-password" -Method PUT -Body $body -ContentType "application/json" -Headers $headers
        Write-Host "✅ 修改密码成功" -ForegroundColor Green
        Write-Host "修改结果: $($response | ConvertTo-Json -Depth 5)" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 修改密码失败: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️ 跳过测试（无token）" -ForegroundColor Yellow
}

# 6. 测试用新密码登录
Write-Host "`n6. 测试用新密码登录" -ForegroundColor Yellow
try {
    $body = @{
        username = "testuser001"
        password = "newpassword123"
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method POST -Body $body -ContentType "application/json"
    $token = $response.data.token
    Write-Host "✅ 新密码登录成功" -ForegroundColor Green
    Write-Host "新Token: $token" -ForegroundColor Cyan
} catch {
    Write-Host "❌ 新密码登录失败: $($_.Exception.Message)" -ForegroundColor Red
    $token = $null
}

# 7. 测试获取会计科目列表
Write-Host "`n7. 测试获取会计科目列表" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/accounting-subjects" -Method GET -Headers $headers
        Write-Host "✅ 获取会计科目列表成功" -ForegroundColor Green
        Write-Host "科目数量: $($response.data.Count)" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 获取会计科目列表失败: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️ 跳过测试（无token）" -ForegroundColor Yellow
}

# 8. 测试获取根科目
Write-Host "`n8. 测试获取根科目" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/accounting-subjects/root" -Method GET -Headers $headers
        Write-Host "✅ 获取根科目成功" -ForegroundColor Green
        Write-Host "根科目数量: $($response.data.Count)" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 获取根科目失败: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️ 跳过测试（无token）" -ForegroundColor Yellow
}

# 9. 测试生成凭证编号
Write-Host "`n9. 测试生成凭证编号" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/vouchers/generate-voucher-no" -Method GET -Headers $headers
        Write-Host "✅ 生成凭证编号成功" -ForegroundColor Green
        Write-Host "凭证编号: $($response.data.voucherNo)" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 生成凭证编号失败: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️ 跳过测试（无token）" -ForegroundColor Yellow
}

# 10. 测试创建凭证
Write-Host "`n10. 测试创建凭证" -ForegroundColor Yellow
if ($token) {
    try {
        $body = @{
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
        $response = Invoke-RestMethod -Uri "$baseUrl/api/vouchers" -Method POST -Body $body -ContentType "application/json" -Headers $headers
        Write-Host "✅ 创建凭证成功" -ForegroundColor Green
        Write-Host "凭证ID: $($response.data.id)" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 创建凭证失败: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️ 跳过测试（无token）" -ForegroundColor Yellow
}

# 11. 测试获取凭证列表
Write-Host "`n11. 测试获取凭证列表" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/vouchers" -Method GET -Headers $headers
        Write-Host "✅ 获取凭证列表成功" -ForegroundColor Green
        Write-Host "凭证数量: $($response.data.Count)" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 获取凭证列表失败: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️ 跳过测试（无token）" -ForegroundColor Yellow
}

# 12. 测试搜索凭证
Write-Host "`n12. 测试搜索凭证" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/vouchers/search" -Method GET -Headers $headers
        Write-Host "✅ 搜索凭证成功" -ForegroundColor Green
        Write-Host "搜索结果数量: $($response.data.content.Count)" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 搜索凭证失败: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️ 跳过测试（无token）" -ForegroundColor Yellow
}

# 13. 测试用户统计
Write-Host "`n13. 测试用户统计" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/users/statistics" -Method GET -Headers $headers
        Write-Host "✅ 用户统计成功" -ForegroundColor Green
        Write-Host "统计结果: $($response | ConvertTo-Json -Depth 5)" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 用户统计失败: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️ 跳过测试（无token）" -ForegroundColor Yellow
}

# 14. 测试用户登出
Write-Host "`n14. 测试用户登出" -ForegroundColor Yellow
if ($token) {
    try {
        $headers = @{ "Authorization" = "Bearer $token" }
        $response = Invoke-RestMethod -Uri "$baseUrl/api/auth/logout" -Method POST -Headers $headers
        Write-Host "✅ 用户登出成功" -ForegroundColor Green
        Write-Host "登出结果: $($response | ConvertTo-Json -Depth 5)" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 用户登出失败: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️ 跳过测试（无token）" -ForegroundColor Yellow
}

Write-Host "`n=== API测试完成 ===" -ForegroundColor Green

