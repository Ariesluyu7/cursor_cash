-- 创建数据库
CREATE DATABASE IF NOT EXISTS cursor_cash CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE cursor_cash;

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(100) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色：ADMIN,ACCOUNTANT,CASHIER,VIEWER',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

-- 创建会计科目表
CREATE TABLE IF NOT EXISTS accounting_subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE COMMENT '科目编码',
    name VARCHAR(100) NOT NULL COMMENT '科目名称',
    parent_id BIGINT DEFAULT NULL COMMENT '父科目ID',
    level TINYINT NOT NULL DEFAULT 1 COMMENT '科目级别：1-一级，2-二级，3-三级',
    category VARCHAR(20) NOT NULL COMMENT '科目类别：ASSET,LIABILITY,EQUITY,REVENUE,EXPENSE',
    sub_category VARCHAR(20) COMMENT '子类别：CURRENT_ASSET,NON_CURRENT_ASSET等',
    balance_direction VARCHAR(10) NOT NULL DEFAULT 'DEBIT' COMMENT '余额方向：DEBIT-借方，CREDIT-贷方',
    is_leaf TINYINT DEFAULT 1 COMMENT '是否叶子节点：1-是，0-否',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (parent_id) REFERENCES accounting_subjects(id)
) COMMENT '会计科目表';

-- 创建凭证表
CREATE TABLE IF NOT EXISTS vouchers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    voucher_no VARCHAR(50) NOT NULL UNIQUE COMMENT '凭证编号',
    voucher_date DATE NOT NULL COMMENT '凭证日期',
    summary VARCHAR(500) COMMENT '摘要',
    total_debit DECIMAL(15,2) NOT NULL DEFAULT 0 COMMENT '借方总额',
    total_credit DECIMAL(15,2) NOT NULL DEFAULT 0 COMMENT '贷方总额',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待审核，APPROVED-已审核，CLOSED-已结转',
    creator_id BIGINT NOT NULL COMMENT '创建人ID',
    approver_id BIGINT COMMENT '审核人ID',
    approved_at TIMESTAMP NULL COMMENT '审核时间',
    attachment_url VARCHAR(500) COMMENT '附件URL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (creator_id) REFERENCES users(id),
    FOREIGN KEY (approver_id) REFERENCES users(id)
) COMMENT '凭证表';

-- 创建凭证明细表
CREATE TABLE IF NOT EXISTS voucher_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    voucher_id BIGINT NOT NULL COMMENT '凭证ID',
    subject_id BIGINT NOT NULL COMMENT '科目ID',
    debit_amount DECIMAL(15,2) DEFAULT 0 COMMENT '借方金额',
    credit_amount DECIMAL(15,2) DEFAULT 0 COMMENT '贷方金额',
    summary VARCHAR(500) COMMENT '摘要',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (voucher_id) REFERENCES vouchers(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES accounting_subjects(id)
) COMMENT '凭证明细表';

-- 创建供应商表
CREATE TABLE IF NOT EXISTS suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '供应商编码',
    name VARCHAR(200) NOT NULL COMMENT '供应商名称',
    contact_person VARCHAR(100) COMMENT '联系人',
    phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(500) COMMENT '联系地址',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-合作中，INACTIVE-已终止',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '供应商表';

-- 创建客户表
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '客户编码',
    name VARCHAR(200) NOT NULL COMMENT '客户名称',
    contact_person VARCHAR(100) COMMENT '联系人',
    phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(500) COMMENT '联系地址',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-合作中，INACTIVE-已终止',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '客户表';

-- 创建供应商账单表
CREATE TABLE IF NOT EXISTS supplier_bills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    bill_no VARCHAR(50) NOT NULL COMMENT '账单编号',
    bill_date DATE NOT NULL COMMENT '账单日期',
    amount DECIMAL(15,2) NOT NULL COMMENT '账单金额',
    bill_type VARCHAR(50) COMMENT '账单类型',
    payment_status VARCHAR(20) DEFAULT 'UNPAID' COMMENT '付款状态：UNPAID-未付，PARTIAL-部分付款，PAID-已付清',
    paid_amount DECIMAL(15,2) DEFAULT 0 COMMENT '已付金额',
    remark VARCHAR(500) COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
) COMMENT '供应商账单表';

-- 创建客户账单表
CREATE TABLE IF NOT EXISTS customer_bills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    bill_no VARCHAR(50) NOT NULL COMMENT '账单编号',
    bill_date DATE NOT NULL COMMENT '账单日期',
    amount DECIMAL(15,2) NOT NULL COMMENT '账单金额',
    bill_type VARCHAR(50) COMMENT '账单类型',
    payment_status VARCHAR(20) DEFAULT 'UNPAID' COMMENT '收款状态：UNPAID-未收，PARTIAL-部分收款，PAID-已收清',
    received_amount DECIMAL(15,2) DEFAULT 0 COMMENT '已收金额',
    remark VARCHAR(500) COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (customer_id) REFERENCES customers(id)
) COMMENT '客户账单表';

-- 创建项目表
CREATE TABLE IF NOT EXISTS projects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '项目编码',
    name VARCHAR(200) NOT NULL COMMENT '项目名称',
    supplier_id BIGINT COMMENT '关联供应商ID',
    customer_id BIGINT COMMENT '关联客户ID',
    manager VARCHAR(100) COMMENT '项目负责人',
    contract_amount DECIMAL(15,2) COMMENT '合同金额',
    received_amount DECIMAL(15,2) DEFAULT 0 COMMENT '已收款金额',
    status VARCHAR(20) DEFAULT 'IN_PROGRESS' COMMENT '项目状态：IN_PROGRESS-进行中，COMPLETED-已完成',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id)
) COMMENT '项目表';

-- 创建调整记录表
CREATE TABLE IF NOT EXISTS adjustment_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    adjustment_date DATE NOT NULL COMMENT '调整日期',
    adjustment_type VARCHAR(50) NOT NULL COMMENT '调整类型',
    description VARCHAR(500) COMMENT '调整说明',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待审核，APPROVED-已审核',
    creator_id BIGINT NOT NULL COMMENT '创建人ID',
    approver_id BIGINT COMMENT '审核人ID',
    approved_at TIMESTAMP NULL COMMENT '审核时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (creator_id) REFERENCES users(id),
    FOREIGN KEY (approver_id) REFERENCES users(id)
) COMMENT '调整记录表';

-- 创建调整明细表
CREATE TABLE IF NOT EXISTS adjustment_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    adjustment_id BIGINT NOT NULL COMMENT '调整记录ID',
    subject_id BIGINT NOT NULL COMMENT '科目ID',
    debit_amount DECIMAL(15,2) DEFAULT 0 COMMENT '借方金额',
    credit_amount DECIMAL(15,2) DEFAULT 0 COMMENT '贷方金额',
    description VARCHAR(500) COMMENT '说明',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (adjustment_id) REFERENCES adjustment_records(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES accounting_subjects(id)
) COMMENT '调整明细表';

-- 创建系统配置表
CREATE TABLE IF NOT EXISTS system_configs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    description VARCHAR(500) COMMENT '配置描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '系统配置表';

-- 插入默认用户
INSERT INTO users (username, password, real_name, role) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '系统管理员', 'ADMIN'),
('accountant', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '会计', 'ACCOUNTANT'),
('cashier', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '出纳', 'CASHIER');

-- 插入默认会计科目
INSERT INTO accounting_subjects (code, name, level, category, sub_category, balance_direction, is_leaf) VALUES
-- 资产类科目
('1001', '库存现金', 1, 'ASSET', 'CURRENT_ASSET', 'DEBIT', 1),
('1002', '银行存款', 1, 'ASSET', 'CURRENT_ASSET', 'DEBIT', 1),
('1122', '应收账款', 1, 'ASSET', 'CURRENT_ASSET', 'DEBIT', 1),
('1401', '原材料', 1, 'ASSET', 'CURRENT_ASSET', 'DEBIT', 1),
('1601', '固定资产', 1, 'ASSET', 'NON_CURRENT_ASSET', 'DEBIT', 1),
('1701', '无形资产', 1, 'ASSET', 'NON_CURRENT_ASSET', 'DEBIT', 1),

-- 负债类科目
('2202', '应付账款', 1, 'LIABILITY', 'CURRENT_LIABILITY', 'CREDIT', 1),
('2203', '预收账款', 1, 'LIABILITY', 'CURRENT_LIABILITY', 'CREDIT', 1),
('2501', '长期借款', 1, 'LIABILITY', 'NON_CURRENT_LIABILITY', 'CREDIT', 1),

-- 所有者权益类科目
('4001', '实收资本', 1, 'EQUITY', 'CAPITAL', 'CREDIT', 1),
('4101', '盈余公积', 1, 'EQUITY', 'CAPITAL', 'CREDIT', 1),
('4103', '本年利润', 1, 'EQUITY', 'PROFIT', 'CREDIT', 1),
('4104', '利润分配', 1, 'EQUITY', 'PROFIT', 'CREDIT', 1),

-- 收入类科目
('6001', '主营业务收入', 1, 'REVENUE', 'OPERATING_REVENUE', 'CREDIT', 1),
('6051', '其他业务收入', 1, 'REVENUE', 'OTHER_REVENUE', 'CREDIT', 1),
('6301', '营业外收入', 1, 'REVENUE', 'NON_OPERATING_REVENUE', 'CREDIT', 1),

-- 费用类科目
('6401', '主营业务成本', 1, 'EXPENSE', 'OPERATING_EXPENSE', 'DEBIT', 1),
('6402', '其他业务成本', 1, 'EXPENSE', 'OTHER_EXPENSE', 'DEBIT', 1),
('6601', '销售费用', 1, 'EXPENSE', 'OPERATING_EXPENSE', 'DEBIT', 1),
('6602', '管理费用', 1, 'EXPENSE', 'OPERATING_EXPENSE', 'DEBIT', 1),
('6603', '财务费用', 1, 'EXPENSE', 'OPERATING_EXPENSE', 'DEBIT', 1),
('6711', '营业外支出', 1, 'EXPENSE', 'NON_OPERATING_EXPENSE', 'DEBIT', 1);

-- 插入默认系统配置
INSERT INTO system_configs (config_key, config_value, description) VALUES
('company_name', '企业记账管理系统', '公司名称'),
('fiscal_year_start', '2024-01-01', '会计年度开始日期'),
('fiscal_year_end', '2024-12-31', '会计年度结束日期'),
('voucher_prefix', 'V', '凭证编号前缀'),
('max_upload_size', '10485760', '最大上传文件大小（字节）');
