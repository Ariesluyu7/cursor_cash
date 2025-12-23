# CSUBooks 迁移指南

## 概述
本指南说明如何将 JinBooks 项目的凭证、出纳、报表、结账、采购管理、销售管理模块迁移到 CSUBooks 项目。

## 命名规则变更
- `jinbooks` → `csubooks`
- `jbx_` 表前缀 → 删除前缀（例如：`jbx_voucher` → `voucher`）
- 包名：`com.jinbooks` → `com.example.cursor_cash`（根据项目结构调整）

## SQL 文件
已创建 `src/main/resources/sql/csubooks_tables.sql`，包含所有相关表结构。

## 需要迁移的模块

### 1. 凭证模块 (Voucher)
**源文件位置：**
- Entity: `jinbooks-core/src/main/java/com/jinbooks/entity/voucher/`
- Service: `jinbooks-persistence/src/main/java/com/jinbooks/persistence/service/VoucherService.java`
- Controller: `jinbooks-web/src/main/java/com/jinbooks/web/voucher/controller/VoucherController.java`
- Mapper: `jinbooks-persistence/src/main/java/com/jinbooks/persistence/mapper/VoucherMapper.java`

**目标位置：**
- Entity: `src/main/java/com/example/cursor_cash/entity/voucher/`
- Service: `src/main/java/com/example/cursor_cash/service/voucher/`
- Controller: `src/main/java/com/example/cursor_cash/controller/voucher/`
- Repository: `src/main/java/com/example/cursor_cash/repository/voucher/`

**主要实体类：**
- Voucher.java
- VoucherItem.java
- VoucherAuxiliary.java
- VoucherItemCashFlow.java

### 2. 出纳模块 (Journal)
**源文件位置：**
- Entity: `jinbooks-core/src/main/java/com/jinbooks/entity/journal/`
- Service: `jinbooks-persistence/src/main/java/com/jinbooks/persistence/service/Journal*.java`
- Controller: `jinbooks-web/src/main/java/com/jinbooks/web/journal/controller/`

**主要实体类：**
- JournalAccount.java
- JournalEntry.java
- JournalSummary.java

### 3. 报表模块 (Statement)
**源文件位置：**
- Entity: `jinbooks-core/src/main/java/com/jinbooks/entity/statement/`
- Service: `jinbooks-persistence/src/main/java/com/jinbooks/persistence/service/Statement*.java`
- Controller: `jinbooks-web/src/main/java/com/jinbooks/web/statement/controller/`

**主要实体类：**
- StatementCashFlow.java
- StatementIncome.java
- StatementBalanceSheet.java
- StatementSubjectBalance.java

### 4. 结账模块 (Settlement)
**源文件位置：**
- Entity: `jinbooks-core/src/main/java/com/jinbooks/entity/book/Settlement.java`
- Service: `jinbooks-persistence/src/main/java/com/jinbooks/persistence/service/SettlementService.java`
- Controller: `jinbooks-web/src/main/java/com/jinbooks/web/book/controller/SettlementController.java`

### 5. 采购管理模块 (Purchase)
**源文件位置：**
- Entity: `jinbooks-core/src/main/java/com/jinbooks/entity/purchase/`
- Service: `jinbooks-persistence/src/main/java/com/jinbooks/persistence/service/PurchaseOrderService.java`
- Controller: `jinbooks-web/src/main/java/com/jinbooks/web/purchase/controller/`

**主要实体类：**
- Supplier.java
- PurchaseOrder.java
- PurchaseOrderItem.java

### 6. 销售管理模块 (Sales)
**源文件位置：**
- Entity: `jinbooks-core/src/main/java/com/jinbooks/entity/sales/`
- Service: `jinbooks-persistence/src/main/java/com/jinbooks/persistence/service/CustomerService.java`、`InvoiceService.java`
- Controller: `jinbooks-web/src/main/java/com/jinbooks/web/sales/controller/`

**主要实体类：**
- Customer.java
- Invoice.java
- InvoiceItem.java

## 迁移步骤

### 步骤 1: 复制实体类
1. 复制所有实体类到目标位置
2. 修改包名：`com.jinbooks.entity.*` → `com.example.cursor_cash.entity.*`
3. 修改表名注解：`@TableName("jbx_xxx")` → `@TableName("xxx")`
4. 检查并更新所有导入语句

### 步骤 2: 复制 Service 层
1. 复制 Service 接口和实现类
2. 修改包名和导入
3. 更新 Mapper 引用（如果使用 MyBatis Plus，需要调整）
4. 检查依赖的其他 Service

### 步骤 3: 复制 Controller 层
1. 复制 Controller 类
2. 修改包名和导入
3. 更新 Service 引用
4. 检查请求映射路径（如果需要修改）

### 步骤 4: 复制 Mapper/Repository
1. 如果使用 MyBatis Plus，复制 Mapper 接口和 XML
2. 如果使用 JPA，创建对应的 Repository 接口
3. 更新 SQL 语句中的表名（删除 jbx_ 前缀）

### 步骤 5: 更新依赖
1. 检查 pom.xml 中的依赖
2. 确保所有必要的依赖都已添加
3. 检查配置文件（application.properties）

### 步骤 6: 测试
1. 运行 SQL 脚本创建表
2. 启动应用
3. 测试各个接口

## 注意事项

1. **表名变更**：所有 SQL 查询中的表名都需要更新
2. **包名变更**：所有 import 语句都需要更新
3. **依赖检查**：确保项目中有必要的依赖（MyBatis Plus、Spring Boot 等）
4. **配置文件**：检查数据库连接配置
5. **枚举类**：如果有枚举类，也需要复制并更新包名

## 快速替换命令（PowerShell）

```powershell
# 替换包名
Get-ChildItem -Recurse -Include *.java | ForEach-Object {
    (Get-Content $_.FullName) -replace 'com\.jinbooks', 'com.example.cursor_cash' | Set-Content $_.FullName
}

# 替换表名注解
Get-ChildItem -Recurse -Include *.java | ForEach-Object {
    (Get-Content $_.FullName) -replace '@TableName\("jbx_', '@TableName("' | Set-Content $_.FullName
}

# 替换 SQL 中的表名（XML 文件）
Get-ChildItem -Recurse -Include *.xml | ForEach-Object {
    (Get-Content $_.FullName) -replace 'jbx_', '' | Set-Content $_.FullName
}
```

## 下一步
根据实际需求，逐步复制和调整各个模块的代码。



