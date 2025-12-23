# 图书馆管理系统 API 文档

## 概述

本系统是一个基于 Spring Boot 的图书馆管理系统，提供用户管理、会计科目管理、凭证管理等功能。系统使用 JWT 进行身份认证，支持多种用户角色。

## 基础信息

- **基础URL**: `http://localhost:8081`
- **认证方式**: JWT Bearer Token
- **内容类型**: `application/json`

## 认证说明

除了登录接口外，所有API都需要在请求头中携带JWT token：

```
Authorization: Bearer <your-jwt-token>
```

## 用户角色

- **ADMIN**: 管理员，拥有所有权限
- **ACCOUNTANT**: 会计，可以管理凭证和查看用户信息
- **CASHIER**: 出纳，可以创建和管理凭证
- **VIEWER**: 查看者，只能查看信息

## 通用响应格式

所有API响应都遵循以下格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1640995200000
}
```

### 响应状态码

- `200`: 成功
- `400`: 请求参数错误
- `401`: 未授权
- `403`: 禁止访问
- `404`: 资源不存在
- `500`: 服务器内部错误

---

## 1. 认证管理 API

### 1.1 用户登录

**接口**: `POST /api/auth/login`

**描述**: 用户登录获取JWT token

**请求体**:
```json
{
  "username": "admin",
  "password": "123456"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "username": "admin",
      "realName": "管理员",
      "email": "admin@example.com",
      "phone": "13800138000",
      "role": "ADMIN",
      "roleDescription": "管理员",
      "status": true,
      "createdAt": "2024-01-01T00:00:00"
    }
  },
  "timestamp": 1640995200000
}
```

### 1.2 获取当前用户信息

**接口**: `GET /api/auth/me`

**描述**: 获取当前登录用户的信息

**请求头**: `Authorization: Bearer <token>`

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "admin",
    "realName": "管理员",
    "email": "admin@example.com",
    "phone": "13800138000",
    "role": "ADMIN",
    "roleDescription": "管理员",
    "status": true,
    "createdAt": "2024-01-01T00:00:00"
  },
  "timestamp": 1640995200000
}
```

### 1.3 用户登出

**接口**: `POST /api/auth/logout`

**描述**: 用户登出

**请求头**: `Authorization: Bearer <token>`

**响应示例**:
```json
{
  "code": 200,
  "message": "登出成功",
  "data": "登出成功",
  "timestamp": 1640995200000
}
```

### 1.4 修改密码

**接口**: `POST /api/auth/change-password`

**描述**: 修改当前用户密码

**请求头**: `Authorization: Bearer <token>`

**请求体**:
```json
{
  "oldPassword": "123456",
  "newPassword": "newpassword123"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "密码修改成功",
  "data": "密码修改成功",
  "timestamp": 1640995200000
}
```

---

## 2. 用户管理 API

### 2.1 用户注册

**接口**: `POST /api/users/register`

**描述**: 用户注册（无需认证）

**请求体**:
```json
{
  "username": "newuser",
  "password": "password123",
  "realName": "新用户",
  "email": "newuser@example.com",
  "phone": "13800138001"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "用户注册成功",
  "data": {
    "id": 4,
    "username": "newuser",
    "realName": "新用户",
    "email": "newuser@example.com",
    "phone": "13800138001",
    "role": "ACCOUNTANT",
    "status": true,
    "createdAt": "2024-01-01T00:00:00",
    "updatedAt": "2024-01-01T00:00:00"
  },
  "timestamp": 1640995200000
}
```

### 2.2 获取当前用户信息

**接口**: `GET /api/users/profile`

**描述**: 获取当前登录用户的详细信息

**请求头**: `Authorization: Bearer <token>`

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "admin",
    "realName": "管理员",
    "email": "admin@example.com",
    "phone": "13800138000",
    "role": "ADMIN",
    "roleDescription": "管理员",
    "status": true,
    "createdAt": "2024-01-01T00:00:00",
    "updatedAt": "2024-01-01T00:00:00"
  },
  "timestamp": 1640995200000
}
```

### 2.3 更新用户信息

**接口**: `PUT /api/users/profile`

**描述**: 更新当前用户的基本信息（不包含用户名、角色等敏感信息）

**请求头**: `Authorization: Bearer <token>`

**请求体**:
```json
{
  "realName": "更新后的姓名",
  "email": "updated@example.com",
  "phone": "13800138002"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "用户信息更新成功",
  "data": {
    "id": 1,
    "username": "admin",
    "realName": "更新后的姓名",
    "email": "updated@example.com",
    "phone": "13800138002",
    "role": "ADMIN",
    "status": true,
    "createdAt": "2024-01-01T00:00:00",
    "updatedAt": "2024-01-01T12:00:00"
  },
  "timestamp": 1640995200000
}
```

### 2.4 修改密码

**接口**: `PUT /api/users/change-password`

**描述**: 修改当前用户密码

**请求头**: `Authorization: Bearer <token>`

**请求体**:
```json
{
  "oldPassword": "oldpassword123",
  "newPassword": "newpassword123"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "密码修改成功",
  "data": "密码修改成功",
  "timestamp": 1640995200000
}
```

---

## 3. 会计科目管理 API

### 3.1 创建会计科目

**接口**: `POST /api/accounting-subjects`

**描述**: 创建新的会计科目

**请求体**:
```json
{
  "code": "1001",
  "name": "库存现金",
  "parentId": null,
  "level": 1,
  "category": "ASSET",
  "subCategory": "CURRENT_ASSET",
  "balanceDirection": "DEBIT",
  "isLeaf": true,
  "status": true
}
```

### 3.2 更新会计科目

**接口**: `PUT /api/accounting-subjects/{id}`

**描述**: 更新会计科目信息

**路径参数**:
- `id`: 科目ID

### 3.3 获取科目信息

**接口**: `GET /api/accounting-subjects/{id}`

**描述**: 根据ID获取科目信息

**路径参数**:
- `id`: 科目ID

### 3.4 根据科目编码获取科目

**接口**: `GET /api/accounting-subjects/code/{code}`

**描述**: 根据科目编码获取科目信息

**路径参数**:
- `code`: 科目编码

### 3.5 获取根科目

**接口**: `GET /api/accounting-subjects/root`

**描述**: 获取所有一级科目

### 3.6 获取子科目

**接口**: `GET /api/accounting-subjects/{parentId}/children`

**描述**: 根据父科目ID获取子科目

**路径参数**:
- `parentId`: 父科目ID

### 3.7 根据类别获取科目

**接口**: `GET /api/accounting-subjects/category/{category}`

**描述**: 根据科目类别获取科目列表

**路径参数**:
- `category`: 科目类别 (ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE)

### 3.8 根据子类别获取科目

**接口**: `GET /api/accounting-subjects/sub-category/{subCategory}`

**描述**: 根据科目子类别获取科目列表

**路径参数**:
- `subCategory`: 科目子类别

### 3.9 根据级别获取科目

**接口**: `GET /api/accounting-subjects/level/{level}`

**描述**: 根据科目级别获取科目列表

**路径参数**:
- `level`: 科目级别 (1, 2, 3, 4)

### 3.10 获取叶子科目

**接口**: `GET /api/accounting-subjects/leaf`

**描述**: 获取所有叶子科目（最底层科目）

### 3.11 搜索科目

**接口**: `GET /api/accounting-subjects/search`

**描述**: 根据科目名称搜索科目

**查询参数**:
- `name`: 科目名称关键字

### 3.12 获取科目树

**接口**: `GET /api/accounting-subjects/tree`

**描述**: 获取科目树形结构

### 3.13 获取所有科目

**接口**: `GET /api/accounting-subjects`

**描述**: 获取所有会计科目

### 3.14 删除科目

**接口**: `DELETE /api/accounting-subjects/{id}`

**描述**: 删除会计科目

**路径参数**:
- `id`: 科目ID

### 3.15 启用/禁用科目

**接口**: `PUT /api/accounting-subjects/{id}/toggle-status`

**描述**: 切换科目启用/禁用状态

**路径参数**:
- `id`: 科目ID

### 3.16 计算科目余额

**接口**: `GET /api/accounting-subjects/{id}/balance`

**描述**: 计算科目余额

**路径参数**:
- `id`: 科目ID

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "subjectId": 1,
    "balance": 10000.00,
    "balanceWithChildren": 15000.00
  },
  "timestamp": 1640995200000
}
```

### 3.17 获取科目统计信息

**接口**: `GET /api/accounting-subjects/statistics`

**描述**: 获取科目统计信息

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "total": 50,
    "root": 5,
    "leaf": 30,
    "asset": 20,
    "liability": 15,
    "equity": 5,
    "revenue": 5,
    "expense": 5
  },
  "timestamp": 1640995200000
}
```

---

## 4. 凭证管理 API

### 4.1 创建凭证

**接口**: `POST /api/vouchers`

**描述**: 创建新的会计凭证

**请求体**:
```json
{
  "voucher": {
    "voucherNo": "PZ20240101001",
    "voucherDate": "2024-01-01",
    "summary": "收到客户付款",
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

### 4.2 更新凭证

**接口**: `PUT /api/vouchers/{id}`

**描述**: 更新凭证信息

**路径参数**:
- `id`: 凭证ID

### 4.3 审核凭证

**接口**: `PUT /api/vouchers/{id}/approve`

**描述**: 审核凭证

**路径参数**:
- `id`: 凭证ID

### 4.4 反审核凭证

**接口**: `PUT /api/vouchers/{id}/unapprove`

**描述**: 反审核凭证

**路径参数**:
- `id`: 凭证ID

### 4.5 结转凭证

**接口**: `PUT /api/vouchers/{id}/close`

**描述**: 结转凭证

**路径参数**:
- `id`: 凭证ID

### 4.6 获取凭证信息

**接口**: `GET /api/vouchers/{id}`

**描述**: 根据ID获取凭证信息

**路径参数**:
- `id`: 凭证ID

### 4.7 根据凭证编号获取凭证

**接口**: `GET /api/vouchers/no/{voucherNo}`

**描述**: 根据凭证编号获取凭证

**路径参数**:
- `voucherNo`: 凭证编号

### 4.8 根据状态获取凭证

**接口**: `GET /api/vouchers/status/{status}`

**描述**: 根据凭证状态获取凭证列表

**路径参数**:
- `status`: 凭证状态 (DRAFT, APPROVED, CLOSED)

### 4.9 根据日期范围获取凭证

**接口**: `GET /api/vouchers/date-range`

**描述**: 根据日期范围获取凭证列表

**查询参数**:
- `startDate`: 开始日期 (yyyy-MM-dd)
- `endDate`: 结束日期 (yyyy-MM-dd)

### 4.10 分页获取凭证

**接口**: `GET /api/vouchers/date-range/page`

**描述**: 根据日期范围分页获取凭证

**查询参数**:
- `startDate`: 开始日期 (yyyy-MM-dd)
- `endDate`: 结束日期 (yyyy-MM-dd)
- `page`: 页码 (默认: 0)
- `size`: 每页大小 (默认: 10)
- `sortBy`: 排序字段 (默认: voucherDate)
- `sortDir`: 排序方向 (默认: desc)

### 4.11 搜索凭证

**接口**: `GET /api/vouchers/search`

**描述**: 根据多个条件搜索凭证

**查询参数**:
- `voucherNo`: 凭证编号（可选）
- `startDate`: 开始日期（可选）
- `endDate`: 结束日期（可选）
- `status`: 凭证状态（可选）
- `summary`: 摘要关键字（可选）
- `page`: 页码（默认: 0）
- `size`: 每页大小（默认: 10）
- `sortBy`: 排序字段（默认: voucherDate）
- `sortDir`: 排序方向（默认: desc）

### 4.12 根据摘要搜索凭证

**接口**: `GET /api/vouchers/search/summary`

**描述**: 根据摘要关键字搜索凭证

**查询参数**:
- `summary`: 摘要关键字

### 4.13 根据凭证编号搜索

**接口**: `GET /api/vouchers/search/voucher-no`

**描述**: 根据凭证编号搜索凭证

**查询参数**:
- `voucherNo`: 凭证编号关键字

### 4.14 获取所有凭证

**接口**: `GET /api/vouchers`

**描述**: 获取所有凭证列表

### 4.15 删除凭证

**接口**: `DELETE /api/vouchers/{id}`

**描述**: 删除凭证

**路径参数**:
- `id`: 凭证ID

### 4.16 生成凭证编号

**接口**: `GET /api/vouchers/generate-voucher-no`

**描述**: 生成新的凭证编号

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "voucherNo": "PZ20240101002"
  },
  "timestamp": 1640995200000
}
```

### 4.17 获取凭证统计信息

**接口**: `GET /api/vouchers/statistics`

**描述**: 获取凭证统计信息

**请求头**: `Authorization: Bearer <token>`

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "pending": 5,
    "created": 20,
    "approved": 15
  },
  "timestamp": 1640995200000
}
```

---

## 5. 数据模型

### 5.1 用户模型 (User)

```json
{
  "id": 1,
  "username": "admin",
  "password": "encrypted_password",
  "realName": "管理员",
  "email": "admin@example.com",
  "phone": "13800138000",
  "role": "ADMIN",
  "status": true,
  "createdAt": "2024-01-01T00:00:00",
  "updatedAt": "2024-01-01T00:00:00"
}
```

**字段说明**:
- `id`: 用户ID
- `username`: 用户名（唯一）
- `password`: 密码（加密存储）
- `realName`: 真实姓名
- `email`: 邮箱
- `phone`: 手机号
- `role`: 用户角色 (ADMIN, ACCOUNTANT, CASHIER, VIEWER)
- `status`: 用户状态 (true: 启用, false: 禁用)
- `createdAt`: 创建时间
- `updatedAt`: 更新时间

### 5.2 会计科目模型 (AccountingSubject)

```json
{
  "id": 1,
  "code": "1001",
  "name": "库存现金",
  "parentId": null,
  "level": 1,
  "category": "ASSET",
  "subCategory": "CURRENT_ASSET",
  "balanceDirection": "DEBIT",
  "isLeaf": true,
  "status": true,
  "createdAt": "2024-01-01T00:00:00",
  "updatedAt": "2024-01-01T00:00:00"
}
```

**字段说明**:
- `id`: 科目ID
- `code`: 科目编码（唯一）
- `name`: 科目名称
- `parentId`: 父科目ID
- `level`: 科目级别 (1-4)
- `category`: 科目类别 (ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE)
- `subCategory`: 科目子类别
- `balanceDirection`: 余额方向 (DEBIT, CREDIT)
- `isLeaf`: 是否为叶子科目
- `status`: 科目状态 (true: 启用, false: 禁用)

### 5.3 凭证模型 (Voucher)

```json
{
  "id": 1,
  "voucherNo": "PZ20240101001",
  "voucherDate": "2024-01-01",
  "summary": "收到客户付款",
  "status": "DRAFT",
  "creator": {
    "id": 1,
    "username": "admin",
    "realName": "管理员"
  },
  "approver": null,
  "approvedAt": null,
  "createdAt": "2024-01-01T00:00:00",
  "updatedAt": "2024-01-01T00:00:00"
}
```

**字段说明**:
- `id`: 凭证ID
- `voucherNo`: 凭证编号（唯一）
- `voucherDate`: 凭证日期
- `summary`: 凭证摘要
- `status`: 凭证状态 (DRAFT, APPROVED, CLOSED)
- `creator`: 创建人信息
- `approver`: 审核人信息
- `approvedAt`: 审核时间

### 5.4 凭证明细模型 (VoucherDetail)

```json
{
  "id": 1,
  "voucherId": 1,
  "subjectId": 1,
  "debitAmount": 10000.00,
  "creditAmount": 0.00,
  "description": "收到现金"
}
```

**字段说明**:
- `id`: 明细ID
- `voucherId`: 凭证ID
- `subjectId`: 科目ID
- `debitAmount`: 借方金额
- `creditAmount`: 贷方金额
- `description`: 明细描述

---

## 6. 错误处理

### 6.1 常见错误码

| 错误码 | 说明 | 解决方案 |
|--------|------|----------|
| 400 | 请求参数错误 | 检查请求参数格式和必填字段 |
| 401 | 未授权 | 检查JWT token是否有效 |
| 403 | 禁止访问 | 检查用户权限 |
| 404 | 资源不存在 | 检查资源ID是否正确 |
| 500 | 服务器内部错误 | 联系系统管理员 |

### 6.2 错误响应示例

```json
{
  "code": 400,
  "message": "用户名不能为空",
  "data": null,
  "timestamp": 1640995200000
}
```

---

## 7. 使用示例

### 7.1 完整用户流程

1. **用户注册**
```bash
curl -X POST http://localhost:8081/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "password": "password123",
    "realName": "新用户",
    "email": "newuser@example.com",
    "phone": "13800138001"
  }'
```

2. **用户登录**
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"newuser","password":"password123"}'
```

3. **获取用户信息**
```bash
curl -X GET http://localhost:8081/api/users/profile \
  -H "Authorization: Bearer <your-jwt-token>"
```

4. **更新用户信息**
```bash
curl -X PUT http://localhost:8081/api/users/profile \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "realName": "更新后的姓名",
    "email": "updated@example.com",
    "phone": "13800138002"
  }'
```

5. **修改密码**
```bash
curl -X PUT http://localhost:8081/api/users/change-password \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "oldPassword": "password123",
    "newPassword": "newpassword123"
  }'
```

6. **创建凭证**
```bash
curl -X POST http://localhost:8081/api/vouchers \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "voucher": {
      "voucherNo": "PZ20240101001",
      "voucherDate": "2024-01-01",
      "summary": "收到客户付款",
      "status": "DRAFT"
    },
    "details": [
      {
        "subjectId": 1,
        "debitAmount": 10000.00,
        "creditAmount": 0.00,
        "description": "收到现金"
      }
    ]
  }'
```

### 7.2 分页查询示例

```bash
curl -X GET "http://localhost:8081/api/vouchers/search?page=0&size=10&sortBy=voucherDate&sortDir=desc" \
  -H "Authorization: Bearer <your-jwt-token>"
```

---

## 8. 注意事项

1. **认证**: 除登录和注册接口外，所有API都需要JWT token认证
2. **用户管理**: 简化为注册、登录、修改信息功能，无需管理员权限
3. **分页**: 支持分页的接口都有默认的分页参数
4. **日期格式**: 所有日期参数都使用 `yyyy-MM-dd` 格式
5. **金额格式**: 所有金额都使用 `BigDecimal` 类型，支持高精度计算
6. **状态管理**: 凭证有状态流转：DRAFT → APPROVED → CLOSED
7. **数据完整性**: 删除操作会检查数据关联性，防止数据不一致
8. **用户角色**: 新注册用户默认为ACCOUNTANT角色

---

## 9. 更新日志

### v1.1.0 (2024-01-15)
- 简化用户管理功能
- 新增用户注册接口（无需认证）
- 简化用户信息管理（无需管理员权限）
- 优化API接口设计

### v1.0.0 (2024-01-01)
- 初始版本发布
- 支持用户管理、会计科目管理、凭证管理
- 实现JWT认证和角色权限控制
- 提供完整的RESTful API接口
