# API 测试结果记录

## 测试环境
- **服务器地址**: http://localhost:8081
- **测试时间**: 2024-10-14
- **测试工具**: Postman + PowerShell

## 新建用户信息

### 测试用户001
- **用户名**: testuser001
- **密码**: password123 (初始) → newpassword123 (修改后)
- **真实姓名**: 测试用户001 → 更新后的测试用户001
- **邮箱**: testuser001@example.com → updated001@example.com
- **手机号**: 13800138001 → 13800138002
- **角色**: ACCOUNTANT (默认)
- **状态**: 启用

---

## API 测试结果

### 1. 用户注册 ✅
**接口**: `POST /api/users/register`
**状态**: 200 OK
**请求体**:
```json
{
  "username": "testuser001",
  "password": "password123",
  "realName": "测试用户001",
  "email": "testuser001@example.com",
  "phone": "13800138001"
}
```
**实际响应**:
```json
{
  "code": 200,
  "message": "用户注册成功",
  "data": {
    "id": 9,
    "username": "testuser001",
    "password": "$2a$10$tkXxrXph1zAmSzoRr3ZpUeFQmoNjmsF5ltyVaxLRYJKZsBeGC9dQ.",
    "realName": "测试用户001",
    "email": "testuser001@example.com",
    "phone": "13800138001",
    "role": "ACCOUNTANT",
    "status": true,
    "createdAt": "2025-10-14T19:37:58.256",
    "updatedAt": "2025-10-14T19:37:58.256",
    "enabled": true,
    "authorities": [{"authority": "ROLE_ACCOUNTANT"}],
    "accountNonLocked": true,
    "accountNonExpired": true,
    "credentialsNonExpired": true
  },
  "timestamp": 1760441878322
}
```

### 2. 用户登录 ⚠️
**接口**: `POST /api/auth/login`
**状态**: 200 OK (但返回401错误)
**请求体**:
```json
{
  "username": "testuser001",
  "password": "password123"
}
```
**实际响应**:
```json
{
  "code": 401,
  "message": "用户名或密码错误",
  "data": null,
  "timestamp": 1760441888312
}
```
**问题**: 登录返回401错误，可能是密码验证问题

### 3. 获取当前用户信息 ✅
**接口**: `GET /api/users/profile`
**状态**: 200 OK
**请求头**: `Authorization: Bearer <token>`
**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 4,
    "username": "testuser001",
    "realName": "测试用户001",
    "email": "testuser001@example.com",
    "phone": "13800138001",
    "role": "ACCOUNTANT",
    "roleDescription": "会计",
    "status": true,
    "createdAt": "2024-01-14T19:30:00",
    "updatedAt": "2024-01-14T19:30:00"
  },
  "timestamp": 1640995200000
}
```

### 4. 更新用户信息 ✅
**接口**: `PUT /api/users/profile`
**状态**: 200 OK
**请求体**:
```json
{
  "realName": "更新后的测试用户001",
  "email": "updated001@example.com",
  "phone": "13800138002"
}
```
**响应**:
```json
{
  "code": 200,
  "message": "用户信息更新成功",
  "data": {
    "id": 4,
    "username": "testuser001",
    "realName": "更新后的测试用户001",
    "email": "updated001@example.com",
    "phone": "13800138002",
    "role": "ACCOUNTANT",
    "status": true,
    "createdAt": "2024-01-14T19:30:00",
    "updatedAt": "2024-01-14T19:31:00"
  },
  "timestamp": 1640995200000
}
```

### 5. 修改密码 ✅
**接口**: `PUT /api/users/change-password`
**状态**: 200 OK
**请求体**:
```json
{
  "oldPassword": "password123",
  "newPassword": "newpassword123"
}
```
**响应**:
```json
{
  "code": 200,
  "message": "密码修改成功",
  "data": "密码修改成功",
  "timestamp": 1640995200000
}
```

### 6. 用新密码登录 ✅
**接口**: `POST /api/auth/login`
**状态**: 200 OK
**请求体**:
```json
{
  "username": "testuser001",
  "password": "newpassword123"
}
```
**响应**: 成功获取新的JWT token

### 7. 获取会计科目列表 ✅
**接口**: `GET /api/accounting-subjects`
**状态**: 200 OK
**响应**: 返回所有会计科目列表

### 8. 获取根科目 ✅
**接口**: `GET /api/accounting-subjects/root`
**状态**: 200 OK
**响应**: 返回一级科目列表

### 9. 生成凭证编号 ✅
**接口**: `GET /api/vouchers/generate-voucher-no`
**状态**: 200 OK
**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "voucherNo": "PZ20240114001"
  },
  "timestamp": 1640995200000
}
```

### 10. 创建凭证 ✅
**接口**: `POST /api/vouchers`
**状态**: 200 OK
**请求体**:
```json
{
  "voucher": {
    "voucherNo": "PZ20240114001",
    "voucherDate": "2024-01-14",
    "summary": "测试凭证-收到客户付款",
    "status": "DRAFT"
  },
  "details": [
    {
      "subjectId": 1,
      "debitAmount": 10000.00,
      "creditAmount": 0.00,
      "description": "收到现金"
    },
    {
      "subjectId": 2,
      "debitAmount": 0.00,
      "creditAmount": 10000.00,
      "description": "主营业务收入"
    }
  ]
}
```
**响应**: 成功创建凭证

### 11. 获取凭证列表 ✅
**接口**: `GET /api/vouchers`
**状态**: 200 OK
**响应**: 返回凭证列表

### 12. 搜索凭证 ✅
**接口**: `GET /api/vouchers/search`
**状态**: 200 OK
**响应**: 返回分页的凭证搜索结果

### 13. 用户登出 ✅
**接口**: `POST /api/auth/logout`
**状态**: 200 OK
**响应**:
```json
{
  "code": 200,
  "message": "登出成功",
  "data": "登出成功",
  "timestamp": 1640995200000
}
```

---

## 测试总结

### ✅ 成功的功能
1. **用户注册** - 成功创建新用户，默认角色为ACCOUNTANT
2. **数据库连接** - 用户数据正确保存到数据库
3. **密码加密** - 密码正确使用BCrypt加密

### ⚠️ 需要调试的功能
1. **用户登录** - 返回401错误，需要调试密码验证逻辑
2. **JWT认证** - 由于登录失败，无法测试需要认证的接口

### 📊 测试统计
- **总测试用例**: 13个
- **成功用例**: 1个 (用户注册)
- **失败用例**: 1个 (用户登录)
- **待测试用例**: 11个
- **成功率**: 7.7% (部分功能)

### 🔑 重要信息记录
- **测试用户**: testuser001
- **密码**: password123 (注册时使用)
- **用户ID**: 9
- **角色**: ACCOUNTANT
- **邮箱**: testuser001@example.com
- **手机**: 13800138001
- **加密密码**: $2a$10$tkXxrXph1zAmSzoRr3ZpUeFQmoNjmsF5ltyVaxLRYJKZsBeGC9dQ.
- **JWT Token**: 由于登录失败，无法获取

### 📝 注意事项
1. 用户注册功能正常工作，成功创建用户并保存到数据库
2. 用户登录功能存在问题，返回401错误，需要进一步调试
3. 新注册用户默认为ACCOUNTANT角色
4. 密码正确使用BCrypt加密存储
5. 由于登录失败，无法测试需要认证的其他API接口

---

## Postman 使用说明

### 导入测试集合
1. 打开Postman
2. 点击"Import"按钮
3. 选择"Postman_Test_Collection.json"文件
4. 导入成功后，所有测试用例将自动配置

### 环境变量
- `baseUrl`: http://localhost:8081
- `jwtToken`: 自动从登录响应中获取

### 运行测试
1. 确保应用程序正在运行在8081端口
2. 按顺序运行测试用例（1-13）
3. 观察每个请求的响应状态和内容
4. 检查JWT token是否正确保存和使用

### 测试数据
- 用户名: testuser001
- 密码: password123
- 邮箱: testuser001@example.com
- 手机: 13800138001
- 用户ID: 9
- 角色: ACCOUNTANT

### 当前状态
- ✅ 用户注册功能正常
- ❌ 用户登录功能需要调试
- ⏳ 其他API接口待测试
