-- CSUBooks 数据库表结构
-- 从 JinBooks 迁移，删除 jbx 前缀，替换 jinbooks 为 csubooks

-- ============================================
-- 凭证相关表
-- ============================================

-- 凭证记录表
CREATE TABLE IF NOT EXISTS `voucher` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL DEFAULT '0' COMMENT '主键',
  `word` varchar(32) COLLATE utf8mb4_bin NOT NULL COMMENT '凭证字：收字第2024第0001号',
  `word_head` varchar(8) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '字头："收"、"付"、"转"等',
  `word_num` int NOT NULL COMMENT '号码',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '所属账套',
  `company_id` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '公司ID',
  `company_name` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '公司名称',
  `remark` varchar(128) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `receipt_num` int NOT NULL DEFAULT '0' COMMENT '附单据数量',
  `debit_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '借方总金额（元）',
  `credit_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '贷方总金额（元）',
  `voucher_year` int NOT NULL COMMENT '年份',
  `voucher_month` int NOT NULL COMMENT '月份',
  `voucher_date` date NOT NULL COMMENT '业务日期',
  `carry_forward` enum('y','n') COLLATE utf8mb4_bin NOT NULL DEFAULT 'n' COMMENT '是否结转损益：y|n',
  `audit_member_id` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '审核人ID',
  `audit_member_name` varchar(64) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '审核人姓名',
  `audit_date` datetime DEFAULT NULL COMMENT '审核时间',
  `sender_id` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '过账人ID',
  `sender_name` varchar(64) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '过账人姓名',
  `sender_date` datetime DEFAULT NULL COMMENT '过账操作时间',
  `manager_id` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '主管ID',
  `manager_name` varchar(64) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '主管姓名',
  `manager_date` datetime DEFAULT NULL COMMENT '主管操作时间',
  `status` enum('draft','reviewing','completed','rejected','cancelled') COLLATE utf8mb4_bin NOT NULL DEFAULT 'draft' COMMENT '状态：暂存-draft，审核中-reviewing，已完成-completed，被拒绝-rejected，已取消-cancelled',
  `created_by` varchar(45) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '制单人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT 'n' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `id` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='凭证记录表';

-- 凭证明细表
CREATE TABLE IF NOT EXISTS `voucher_item` (
  `id` varchar(45) NOT NULL DEFAULT '0' COMMENT '主键',
  `book_id` varchar(45) NOT NULL,
  `voucher_id` varchar(45) NOT NULL COMMENT '凭证ID',
  `voucher_date` date DEFAULT NULL COMMENT '业务日期',
  `summary` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '摘要',
  `subject_id` varchar(45) NOT NULL COMMENT '会计科目ID',
  `subject_name` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '科目名称',
  `subject_code` varchar(56) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '科目编号',
  `debit_amount` decimal(10,2) DEFAULT NULL COMMENT '借方金额',
  `credit_amount` decimal(10,2) DEFAULT NULL COMMENT '贷方金额',
  `num` int DEFAULT NULL COMMENT '数量',
  `price` decimal(10,0) DEFAULT NULL COMMENT '单价',
  `cumulative_debit` decimal(10,0) DEFAULT NULL COMMENT '期初累计借方',
  `cumulative_credit` decimal(10,0) DEFAULT NULL COMMENT '期初累计贷方',
  `subject_balance` decimal(10,2) NOT NULL COMMENT '科目余额',
  `carry_forward` bit(1) NOT NULL DEFAULT b'0' COMMENT '结转损益',
  `created_by` varchar(45) DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) DEFAULT 'n' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_voucher_id` (`voucher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC COMMENT='凭证明细表';

-- 凭证明细辅助核算关联表
CREATE TABLE IF NOT EXISTS `voucher_auxiliary` (
  `id` varchar(45) NOT NULL DEFAULT '0' COMMENT '主键',
  `book_id` varchar(45) NOT NULL,
  `voucher_id` varchar(45) NOT NULL COMMENT '凭证ID',
  `voucher_item_id` varchar(45) NOT NULL COMMENT '凭证明细ID',
  `auxiliary` varchar(2) NOT NULL COMMENT '辅助核算类型',
  `auxiliary_name` varchar(32) NOT NULL COMMENT '辅助核算类型名称',
  `item_id` varchar(45) NOT NULL COMMENT '核算对象ID',
  `item_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '核算对象名称',
  PRIMARY KEY (`id`),
  KEY `idx_voucher_item_id` (`voucher_item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=DYNAMIC COMMENT='凭证明细辅助核算关联表';

-- 凭证项现金流量关系表
CREATE TABLE IF NOT EXISTS `voucher_item_cash_flow` (
  `id` varchar(45) NOT NULL COMMENT '主键ID',
  `voucher_item_id` varchar(45) NOT NULL COMMENT '凭证项ID',
  `cash_flow_item_code` varchar(128) DEFAULT NULL COMMENT '现金流量助记码',
  `cash_flow_balance` decimal(18,2) DEFAULT '0.00' COMMENT '现金流量金额',
  `cash_flow_item_type` tinyint NOT NULL DEFAULT '0' COMMENT '项目类型：0-主表；1-补充资料',
  `book_id` varchar(45) NOT NULL COMMENT '账套ID',
  `created_by` varchar(45) DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_voucher_item_id` (`voucher_item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='凭证项现金流量关系表';

-- ============================================
-- 出纳（日记账）相关表
-- ============================================

-- 账户表
CREATE TABLE IF NOT EXISTS `journal_account` (
  `id` varchar(50) NOT NULL,
  `book_id` varchar(50) DEFAULT NULL COMMENT '账套ID',
  `category` varchar(45) DEFAULT 'deposit' COMMENT '账户类型：现金cash  银行deposit',
  `acc_code` varchar(50) DEFAULT NULL COMMENT '账户编码',
  `acc_name` varchar(50) DEFAULT NULL COMMENT '账户名称',
  `subject_id` varchar(50) DEFAULT NULL COMMENT '入账科目',
  `currency` varchar(10) DEFAULT NULL COMMENT '币种',
  `bank_no` varchar(30) DEFAULT NULL COMMENT '银行账户',
  `bank` varchar(100) DEFAULT NULL COMMENT '银行名称/机构',
  `opening_balance` decimal(10,2) DEFAULT '0.00' COMMENT '期初余额',
  `balance` decimal(10,2) DEFAULT '0.00' COMMENT '可用余额',
  `sort_index` int DEFAULT NULL,
  `description` varchar(200) DEFAULT NULL COMMENT '备注',
  `created_by` varchar(45) DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) DEFAULT 'n' COMMENT '删除标记',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='账户';

-- 日记账表
CREATE TABLE IF NOT EXISTS `journal_entry` (
  `id` varchar(50) NOT NULL,
  `book_id` varchar(50) DEFAULT NULL COMMENT '账套ID',
  `remark` varchar(500) DEFAULT NULL COMMENT '摘要',
  `category` varchar(45) DEFAULT 'deposit' COMMENT '账户类型：现金cash  银行deposit',
  `acc_id` varchar(45) DEFAULT NULL,
  `acc_code` varchar(45) DEFAULT NULL,
  `acc_name` varchar(45) DEFAULT NULL,
  `subject_id` varchar(45) DEFAULT NULL COMMENT '科目',
  `voucher_id` varchar(45) DEFAULT NULL COMMENT '凭证编码',
  `direction` varchar(1) DEFAULT 'i' COMMENT '方向收入和支出，  I或E，Income and Expenditure',
  `income` decimal(10,2) DEFAULT NULL COMMENT '收入',
  `expenditure` decimal(10,2) DEFAULT NULL COMMENT '支出',
  `balance` decimal(10,2) DEFAULT NULL COMMENT '本次记账后余额',
  `description` varchar(200) DEFAULT NULL COMMENT '备注',
  `trade_date` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '交易日期',
  `created_by` varchar(45) DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) DEFAULT 'n' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_acc_id` (`acc_id`),
  KEY `idx_trade_date` (`trade_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='日记账';

-- 收支汇总表
CREATE TABLE IF NOT EXISTS `journal_summary` (
  `id` varchar(50) NOT NULL,
  `book_id` varchar(50) DEFAULT NULL COMMENT '账套ID',
  `year_period` int DEFAULT NULL,
  `years` int DEFAULT NULL,
  `periods` int DEFAULT NULL,
  `category` varchar(45) DEFAULT 'deposit' COMMENT '账户类型：现金cash  银行deposit',
  `acc_code` varchar(50) DEFAULT NULL COMMENT '账户编码',
  `acc_name` varchar(50) DEFAULT NULL COMMENT '账户名称',
  `currency` varchar(10) DEFAULT NULL COMMENT '币种',
  `opening_balance` decimal(10,2) DEFAULT '0.00' COMMENT '期初余额',
  `closing_balance` decimal(10,2) DEFAULT '0.00' COMMENT '期末余额',
  `income` decimal(10,2) DEFAULT '0.00' COMMENT '收入',
  `expenditure` decimal(10,2) DEFAULT '0.00' COMMENT '支出',
  `year_income` decimal(10,2) DEFAULT NULL,
  `year_expenditure` decimal(10,2) DEFAULT NULL,
  `sort_index` int DEFAULT NULL,
  `description` varchar(200) DEFAULT NULL COMMENT '备注',
  `created_by` varchar(45) DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) DEFAULT 'n' COMMENT '删除标记',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收支汇总表';

-- ============================================
-- 结账相关表
-- ============================================

-- 结账表
CREATE TABLE IF NOT EXISTS `settlement` (
  `id` varchar(45) NOT NULL,
  `book_id` varchar(45) DEFAULT NULL,
  `year` int DEFAULT NULL,
  `year_period` varchar(10) DEFAULT NULL COMMENT '账期，年-月',
  `ending_balance` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '期末余额',
  `status` tinyint DEFAULT NULL,
  `created_by` varchar(45) DEFAULT NULL,
  `created_date` datetime DEFAULT NULL,
  `modified_by` varchar(45) DEFAULT NULL,
  `modified_date` datetime DEFAULT NULL,
  `deleted` varchar(1) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_book_id_year_period` (`book_id`, `year_period`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='结账表';

-- 结转凭证关联表
CREATE TABLE IF NOT EXISTS `settlement_carryforward` (
  `id` varchar(45) NOT NULL,
  `book_id` varchar(45) DEFAULT NULL,
  `year` smallint DEFAULT NULL,
  `year_period` varchar(10) DEFAULT NULL,
  `voucher_id` varchar(45) DEFAULT NULL,
  `voucher_template_id` varchar(45) DEFAULT NULL,
  `created_by` varchar(45) DEFAULT NULL,
  `created_date` datetime DEFAULT NULL,
  `modified_by` varchar(45) DEFAULT NULL,
  `modified_date` datetime DEFAULT NULL,
  `deleted` varchar(1) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='结转凭证关联';

-- ============================================
-- 报表相关表
-- ============================================

-- 现金流量表
CREATE TABLE IF NOT EXISTS `statement_cash_flow` (
  `id` varchar(45) NOT NULL COMMENT '主键',
  `report_date` date NOT NULL COMMENT '报表时间',
  `period_type` enum('month','quarter','year','halfYear') NOT NULL COMMENT '报表周期（如：月度、季度、年度）',
  `sort_index` int DEFAULT '10' COMMENT '排序序号',
  `item_name` varchar(255) DEFAULT NULL COMMENT '财务项目的名称',
  `item_code` varchar(32) DEFAULT NULL COMMENT '财务项目的code',
  `current_amount` decimal(18,2) DEFAULT NULL COMMENT '本年累计金额',
  `monthly_amount` decimal(18,2) NOT NULL COMMENT '本月金额',
  `book_id` varchar(45) NOT NULL COMMENT '账套ID',
  `created_by` varchar(45) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT 'n' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_book_id_report_date` (`book_id`, `report_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='现金流量表';

-- 利润表
CREATE TABLE IF NOT EXISTS `statement_income` (
  `id` varchar(45) NOT NULL COMMENT '主键',
  `book_id` varchar(45) NOT NULL COMMENT '账套ID',
  `year_period` varchar(7) NOT NULL COMMENT '报表期间',
  `period_type` enum('month','quarter','year','halfYear') NOT NULL COMMENT '报表周期（如：月度、季度、年度）',
  `created_by` varchar(45) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT 'n' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_book_id_year_period` (`book_id`, `year_period`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='利润表';

-- 资产负债表
CREATE TABLE IF NOT EXISTS `statement_balance_sheet` (
  `id` varchar(45) NOT NULL COMMENT '主键',
  `book_id` varchar(45) NOT NULL COMMENT '账套ID',
  `year_period` varchar(7) NOT NULL COMMENT '报表期间',
  `period_type` enum('month','quarter','year','halfYear') NOT NULL COMMENT '报表周期（如：月度、季度、年度）',
  `created_by` varchar(45) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT 'n' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_book_id_year_period` (`book_id`, `year_period`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='资产负债表';

-- 科目余额表
CREATE TABLE IF NOT EXISTS `statement_subject_balance` (
  `id` varchar(45) NOT NULL COMMENT '主键',
  `book_id` varchar(45) NOT NULL COMMENT '账套ID',
  `year_period` varchar(7) NOT NULL COMMENT '报表期间',
  `period_type` enum('month','quarter','year','halfYear') NOT NULL COMMENT '报表周期',
  `subject_id` varchar(45) NOT NULL COMMENT '科目ID',
  `subject_code` varchar(50) DEFAULT NULL COMMENT '科目编码',
  `subject_name` varchar(200) DEFAULT NULL COMMENT '科目名称',
  `opening_debit` decimal(18,2) DEFAULT '0.00' COMMENT '期初借方',
  `opening_credit` decimal(18,2) DEFAULT '0.00' COMMENT '期初贷方',
  `current_debit` decimal(18,2) DEFAULT '0.00' COMMENT '本期借方',
  `current_credit` decimal(18,2) DEFAULT '0.00' COMMENT '本期贷方',
  `ending_debit` decimal(18,2) DEFAULT '0.00' COMMENT '期末借方',
  `ending_credit` decimal(18,2) DEFAULT '0.00' COMMENT '期末贷方',
  `created_by` varchar(45) DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) DEFAULT 'n' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_book_id_year_period` (`book_id`, `year_period`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='科目余额表';

-- ============================================
-- 采购管理相关表
-- ============================================

-- 供应商表
CREATE TABLE IF NOT EXISTS `supplier` (
  `id` VARCHAR(64) NOT NULL COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '供应商名称',
  `code` VARCHAR(50) DEFAULT NULL COMMENT '供应商编码',
  `contact_person` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `contact_email` VARCHAR(100) DEFAULT NULL COMMENT '联系邮箱',
  `address` VARCHAR(200) DEFAULT NULL COMMENT '地址',
  `tax_number` VARCHAR(50) DEFAULT NULL COMMENT '税号',
  `bank_name` VARCHAR(100) DEFAULT NULL COMMENT '开户银行',
  `bank_account` VARCHAR(50) DEFAULT NULL COMMENT '银行账号',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `status` INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `book_id` BIGINT COMMENT '账套ID',
  `created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
  `created_date` DATETIME DEFAULT NULL COMMENT '创建时间',
  `modified_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
  `modified_date` DATETIME DEFAULT NULL COMMENT '更新时间',
  `deleted` CHAR(1) DEFAULT 'n' COMMENT '删除标志：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`),
  KEY `idx_code` (`code`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 采购订单表
CREATE TABLE IF NOT EXISTS `purchase_order` (
  `id` VARCHAR(64) NOT NULL COMMENT '主键ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
  `supplier_id` VARCHAR(64) NOT NULL COMMENT '供应商ID',
  `supplier_name` VARCHAR(100) DEFAULT NULL COMMENT '供应商名称',
  `order_date` DATE NOT NULL COMMENT '订单日期',
  `expected_date` DATE DEFAULT NULL COMMENT '预计到货日期',
  `total_amount` DECIMAL(18,2) DEFAULT 0.00 COMMENT '订单总金额',
  `tax_amount` DECIMAL(18,2) DEFAULT 0.00 COMMENT '税额',
  `amount_with_tax` DECIMAL(18,2) DEFAULT 0.00 COMMENT '含税总金额',
  `currency` VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
  `payment_method` VARCHAR(50) DEFAULT NULL COMMENT '付款方式',
  `payment_term` VARCHAR(50) DEFAULT NULL COMMENT '付款条件',
  `delivery_address` VARCHAR(200) DEFAULT NULL COMMENT '交货地址',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `status` INT DEFAULT 0 COMMENT '订单状态：0-草稿，1-已提交，2-已审核，3-已发货，4-已完成，5-已取消',
  `created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
  `created_date` DATETIME DEFAULT NULL COMMENT '创建时间',
  `modified_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
  `modified_date` DATETIME DEFAULT NULL COMMENT '更新时间',
  `deleted` CHAR(1) DEFAULT 'n' COMMENT '删除标志：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_order_date` (`order_date`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单表';

-- 采购订单明细表
CREATE TABLE IF NOT EXISTS `purchase_order_item` (
  `id` VARCHAR(64) NOT NULL COMMENT '主键ID',
  `order_id` VARCHAR(64) NOT NULL COMMENT '订单ID',
  `item_no` INT NOT NULL COMMENT '行号',
  `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `product_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
  `specification` VARCHAR(200) DEFAULT NULL COMMENT '规格型号',
  `unit` VARCHAR(20) DEFAULT NULL COMMENT '单位',
  `quantity` DECIMAL(18,4) NOT NULL COMMENT '数量',
  `unit_price` DECIMAL(18,4) NOT NULL COMMENT '单价',
  `amount` DECIMAL(18,2) NOT NULL COMMENT '金额',
  `tax_rate` DECIMAL(5,2) DEFAULT 0.00 COMMENT '税率（%）',
  `tax_amount` DECIMAL(18,2) DEFAULT 0.00 COMMENT '税额',
  `amount_with_tax` DECIMAL(18,2) DEFAULT 0.00 COMMENT '含税金额',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
  `created_date` DATETIME DEFAULT NULL COMMENT '创建时间',
  `modified_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
  `modified_date` DATETIME DEFAULT NULL COMMENT '更新时间',
  `deleted` CHAR(1) DEFAULT 'n' COMMENT '删除标志：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单明细表';

-- ============================================
-- 销售管理相关表
-- ============================================

-- 客户表
CREATE TABLE IF NOT EXISTS `customer` (
  `id` varchar(64) NOT NULL COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '客户名称',
  `code` varchar(50) DEFAULT NULL COMMENT '客户编码',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) DEFAULT NULL COMMENT '联系邮箱',
  `address` varchar(200) DEFAULT NULL COMMENT '地址',
  `tax_number` varchar(50) DEFAULT NULL COMMENT '税号',
  `bank_name` varchar(100) DEFAULT NULL COMMENT '开户银行',
  `bank_account` varchar(50) DEFAULT NULL COMMENT '银行账号',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `status` int(11) NOT NULL DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `book_id` varchar(64) DEFAULT NULL COMMENT '账套ID',
  `created_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `modified_date` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` char(1) NOT NULL DEFAULT 'n' COMMENT '删除标志：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`),
  KEY `idx_code` (`code`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- 发票表
CREATE TABLE IF NOT EXISTS `invoice` (
  `id` varchar(64) NOT NULL COMMENT '主键ID',
  `invoice_no` varchar(50) NOT NULL COMMENT '发票编号',
  `customer_id` varchar(64) NOT NULL COMMENT '客户ID',
  `customer_name` varchar(100) NOT NULL COMMENT '客户名称',
  `invoice_date` date NOT NULL COMMENT '发票日期',
  `total_amount` decimal(18,2) DEFAULT '0.00' COMMENT '发票总金额',
  `tax_amount` decimal(18,2) DEFAULT '0.00' COMMENT '税额',
  `amount_with_tax` decimal(18,2) DEFAULT '0.00' COMMENT '含税总金额',
  `currency` varchar(10) DEFAULT 'CNY' COMMENT '币种',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `book_id` varchar(64) DEFAULT NULL COMMENT '账套ID',
  `created_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `modified_date` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` char(1) NOT NULL DEFAULT 'n' COMMENT '删除标志：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_invoice_no` (`invoice_no`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_invoice_date` (`invoice_date`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票表';

-- 发票明细表
CREATE TABLE IF NOT EXISTS `invoice_item` (
  `id` varchar(64) NOT NULL COMMENT '主键ID',
  `invoice_id` varchar(64) NOT NULL COMMENT '发票ID',
  `item_no` int(11) NOT NULL COMMENT '行号',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `revenue_subject_id` varchar(64) NOT NULL COMMENT '收入科目ID',
  `revenue_subject_name` varchar(100) NOT NULL COMMENT '收入科目名称',
  `unit_price` decimal(18,2) NOT NULL COMMENT '单价',
  `quantity` decimal(18,2) NOT NULL COMMENT '数量',
  `amount` decimal(18,2) NOT NULL COMMENT '小计（金额）',
  `tax_rate` decimal(5,2) DEFAULT '0.00' COMMENT '税率（%）',
  `tax_amount` decimal(18,2) DEFAULT '0.00' COMMENT '税额',
  `amount_with_tax` decimal(18,2) DEFAULT '0.00' COMMENT '含税金额',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `created_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `modified_date` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` char(1) NOT NULL DEFAULT 'n' COMMENT '删除标志：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_invoice_id` (`invoice_id`),
  KEY `idx_item_no` (`item_no`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票明细表';

-- ============================================
-- 报表相关表
-- ============================================

-- 现金流量表
CREATE TABLE IF NOT EXISTS `statement_cash_flow` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `report_date` date NOT NULL COMMENT '报表日期（期末日期）',
  `period_type` varchar(20) COLLATE utf8mb4_bin NOT NULL COMMENT '报表周期（如：month、quarter、year、halfYear）',
  `sort_index` int DEFAULT '10' COMMENT '排序序号',
  `item_name` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '财务项目的名称',
  `item_code` varchar(32) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '财务项目的code',
  `current_amount` decimal(18,2) DEFAULT NULL COMMENT '本年累计金额',
  `monthly_amount` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '本月金额',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_book_id_report_date` (`book_id`, `report_date`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='现金流量表';

-- 利润表
CREATE TABLE IF NOT EXISTS `statement_income` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `year_period` varchar(7) COLLATE utf8mb4_bin NOT NULL COMMENT '报表期间（如：2025-03）',
  `period_type` varchar(20) COLLATE utf8mb4_bin NOT NULL COMMENT '报表周期（如：month、quarter、year、halfYear）',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_book_id_year_period` (`book_id`, `year_period`, `period_type`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='利润表';

-- 资产负债表
CREATE TABLE IF NOT EXISTS `statement_balance_sheet` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `year_period` varchar(7) COLLATE utf8mb4_bin NOT NULL COMMENT '报表期间（如：2025-03）',
  `period_type` varchar(20) COLLATE utf8mb4_bin NOT NULL COMMENT '报表周期（如：month、quarter、year、halfYear）',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_book_id_year_period` (`book_id`, `year_period`, `period_type`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='资产负债表';

-- 科目余额表
CREATE TABLE IF NOT EXISTS `statement_subject_balance` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `year_period` varchar(7) COLLATE utf8mb4_bin NOT NULL COMMENT '报表期间（如：2025-03）',
  `period_type` varchar(20) COLLATE utf8mb4_bin NOT NULL COMMENT '报表周期（如：month、quarter、year、halfYear）',
  `subject_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '科目ID',
  `subject_code` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '科目编码',
  `subject_name` varchar(200) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '科目名称',
  `opening_debit` decimal(18,2) DEFAULT '0.00' COMMENT '期初借方',
  `opening_credit` decimal(18,2) DEFAULT '0.00' COMMENT '期初贷方',
  `current_debit` decimal(18,2) DEFAULT '0.00' COMMENT '本期借方',
  `current_credit` decimal(18,2) DEFAULT '0.00' COMMENT '本期贷方',
  `ending_debit` decimal(18,2) DEFAULT '0.00' COMMENT '期末借方',
  `ending_credit` decimal(18,2) DEFAULT '0.00' COMMENT '期末贷方',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_book_id_year_period` (`book_id`, `year_period`, `period_type`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_subject_code` (`subject_code`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='科目余额表';

-- ============================================
-- 出纳（日记账）相关表
-- ============================================

-- 日记账账户表
CREATE TABLE IF NOT EXISTS `journal_account` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `category` varchar(20) COLLATE utf8mb4_bin NOT NULL COMMENT '账户类型：cash-现金，deposit-银行',
  `acc_code` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '账户编码',
  `acc_name` varchar(200) COLLATE utf8mb4_bin NOT NULL COMMENT '账户名称',
  `subject_id` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '科目ID',
  `currency` varchar(10) COLLATE utf8mb4_bin DEFAULT 'CNY' COMMENT '币种',
  `bank_no` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '银行账号',
  `bank` varchar(200) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '银行名称',
  `sort_index` int DEFAULT '0' COMMENT '排序序号',
  `opening_balance` decimal(18,2) DEFAULT '0.00' COMMENT '期初余额',
  `balance` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '可用余额',
  `description` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '描述',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_category` (`category`),
  KEY `idx_acc_code` (`acc_code`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='日记账账户表';

-- 日记账分录表
CREATE TABLE IF NOT EXISTS `journal_entry` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `category` varchar(20) COLLATE utf8mb4_bin NOT NULL COMMENT '账户类型：cash-现金，deposit-银行',
  `remark` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `acc_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账户ID',
  `acc_code` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '账户编码',
  `acc_name` varchar(200) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '账户名称',
  `subject_id` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '科目ID',
  `voucher_id` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '凭证ID',
  `direction` varchar(1) COLLATE utf8mb4_bin NOT NULL COMMENT '方向：I-收入，E-支出，O-期初',
  `income` decimal(18,2) DEFAULT '0.00' COMMENT '收入金额',
  `expenditure` decimal(18,2) DEFAULT '0.00' COMMENT '支出金额',
  `balance` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '余额',
  `trade_date` datetime NOT NULL COMMENT '交易时间',
  `description` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '描述',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_acc_id` (`acc_id`),
  KEY `idx_voucher_id` (`voucher_id`),
  KEY `idx_trade_date` (`trade_date`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='日记账分录表';

-- 日记账汇总表
CREATE TABLE IF NOT EXISTS `journal_summary` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `year_period` int NOT NULL COMMENT '年度N期（如：202501）',
  `years` int NOT NULL COMMENT '年度',
  `periods` int NOT NULL COMMENT '第*期',
  `category` varchar(20) COLLATE utf8mb4_bin NOT NULL COMMENT '账户类型：cash-现金，deposit-银行',
  `acc_code` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '账户编码',
  `acc_name` varchar(200) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '账户名称',
  `currency` varchar(10) COLLATE utf8mb4_bin DEFAULT 'CNY' COMMENT '币种',
  `opening_balance` decimal(18,2) DEFAULT '0.00' COMMENT '期初余额',
  `closing_balance` decimal(18,2) DEFAULT '0.00' COMMENT '期末余额',
  `income` decimal(18,2) DEFAULT '0.00' COMMENT '收入',
  `expenditure` decimal(18,2) DEFAULT '0.00' COMMENT '支出',
  `year_income` decimal(18,2) DEFAULT '0.00' COMMENT '年初到本月收入',
  `year_expenditure` decimal(18,2) DEFAULT '0.00' COMMENT '年初到本月支出',
  `description` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '描述',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_book_id_year_period` (`book_id`, `year_period`),
  KEY `idx_acc_code` (`acc_code`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='日记账汇总表';

-- ============================================
-- 结账相关表
-- ============================================

-- 结账记录表
CREATE TABLE IF NOT EXISTS `settlement` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `year` int NOT NULL COMMENT '所属年份',
  `year_period` varchar(7) COLLATE utf8mb4_bin NOT NULL COMMENT '账期（如：2025-03）',
  `ending_balance` decimal(18,2) DEFAULT NULL COMMENT '期末余额',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态：0-未结账，1-已结账',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_book_id_year_period` (`book_id`, `year_period`),
  KEY `idx_year` (`year`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='结账记录表';

-- 期末结转记录表
CREATE TABLE IF NOT EXISTS `settlement_carryforward` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `year` int NOT NULL COMMENT '所属年份',
  `year_period` varchar(7) COLLATE utf8mb4_bin NOT NULL COMMENT '账期（如：2025-03）',
  `voucher_id` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '凭证ID',
  `voucher_template_id` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '凭证模板ID',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_book_id_year_period` (`book_id`, `year_period`),
  KEY `idx_voucher_id` (`voucher_id`),
  KEY `idx_voucher_template_id` (`voucher_template_id`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='期末结转记录表';

-- ============================================
-- 采购管理相关表
-- ============================================

-- 采购订单表
CREATE TABLE IF NOT EXISTS `purchase_order` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `order_no` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '订单编号',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `supplier_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '供应商ID',
  `supplier_name` varchar(200) COLLATE utf8mb4_bin NOT NULL COMMENT '供应商名称',
  `order_date` date NOT NULL COMMENT '订单日期',
  `expected_date` date DEFAULT NULL COMMENT '预计到货日期',
  `total_amount` decimal(18,2) DEFAULT '0.00' COMMENT '订单总金额',
  `tax_amount` decimal(18,2) DEFAULT '0.00' COMMENT '税额',
  `amount_with_tax` decimal(18,2) DEFAULT '0.00' COMMENT '含税总金额',
  `currency` varchar(10) COLLATE utf8mb4_bin DEFAULT 'CNY' COMMENT '币种',
  `payment_method` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '付款方式',
  `payment_term` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '付款条件',
  `delivery_address` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '交货地址',
  `remark` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `status` int NOT NULL DEFAULT '0' COMMENT '订单状态：0-草稿，1-已提交，2-已审核，3-已发货，4-已完成，5-已取消',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_order_date` (`order_date`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='采购订单表';

-- 采购订单明细表
CREATE TABLE IF NOT EXISTS `purchase_order_item` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `order_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '订单ID',
  `item_no` int NOT NULL COMMENT '行号',
  `product_name` varchar(200) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '商品名称',
  `product_code` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '商品编码',
  `specification` varchar(200) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '单位',
  `quantity` decimal(18,2) DEFAULT '0.00' COMMENT '数量',
  `unit_price` decimal(18,2) DEFAULT '0.00' COMMENT '单价',
  `amount` decimal(18,2) DEFAULT '0.00' COMMENT '金额',
  `tax_rate` decimal(5,2) DEFAULT '0.00' COMMENT '税率（%）',
  `tax_amount` decimal(18,2) DEFAULT '0.00' COMMENT '税额',
  `amount_with_tax` decimal(18,2) DEFAULT '0.00' COMMENT '含税金额',
  `remark` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_item_no` (`item_no`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='采购订单明细表';

-- 供应商表
CREATE TABLE IF NOT EXISTS `supplier` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `name` varchar(200) COLLATE utf8mb4_bin NOT NULL COMMENT '供应商名称',
  `code` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '供应商编码',
  `contact_person` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '联系邮箱',
  `address` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '地址',
  `tax_number` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '税号',
  `bank_name` varchar(200) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '开户银行',
  `bank_account` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '银行账号',
  `remark` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `status` int NOT NULL DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_code` (`code`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='供应商表';

-- ============================================
-- 销售管理相关表
-- ============================================

-- 发票表
CREATE TABLE IF NOT EXISTS `invoice` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `invoice_no` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '发票编号',
  `customer_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '客户ID',
  `customer_name` varchar(200) COLLATE utf8mb4_bin NOT NULL COMMENT '客户名称',
  `invoice_date` date NOT NULL COMMENT '发票日期',
  `total_amount` decimal(18,2) DEFAULT '0.00' COMMENT '发票总金额',
  `tax_amount` decimal(18,2) DEFAULT '0.00' COMMENT '税额',
  `amount_with_tax` decimal(18,2) DEFAULT '0.00' COMMENT '含税总金额',
  `currency` varchar(10) COLLATE utf8mb4_bin DEFAULT 'CNY' COMMENT '币种',
  `remark` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_invoice_no` (`invoice_no`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_invoice_date` (`invoice_date`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='发票表';

-- 发票明细表
CREATE TABLE IF NOT EXISTS `invoice_item` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `invoice_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '发票ID',
  `item_no` int NOT NULL COMMENT '行号',
  `description` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '描述',
  `revenue_subject_id` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '收入科目ID',
  `revenue_subject_name` varchar(200) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '收入科目名称',
  `unit_price` decimal(18,2) DEFAULT '0.00' COMMENT '单价',
  `quantity` decimal(18,2) DEFAULT '0.00' COMMENT '数量',
  `amount` decimal(18,2) DEFAULT '0.00' COMMENT '小计（金额）',
  `tax_rate` decimal(5,2) DEFAULT '0.00' COMMENT '税率（%）',
  `tax_amount` decimal(18,2) DEFAULT '0.00' COMMENT '税额',
  `amount_with_tax` decimal(18,2) DEFAULT '0.00' COMMENT '含税金额',
  `remark` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_invoice_id` (`invoice_id`),
  KEY `idx_item_no` (`item_no`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='发票明细表';

-- 客户表
CREATE TABLE IF NOT EXISTS `customer` (
  `id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '主键',
  `book_id` varchar(45) COLLATE utf8mb4_bin NOT NULL COMMENT '账套ID',
  `name` varchar(200) COLLATE utf8mb4_bin NOT NULL COMMENT '客户名称',
  `code` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '客户编码',
  `contact_person` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '联系邮箱',
  `address` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '地址',
  `tax_number` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '税号',
  `bank_name` varchar(200) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '开户银行',
  `bank_account` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '银行账号',
  `remark` varchar(500) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '备注',
  `status` int NOT NULL DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `created_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建人',
  `created_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modified_by` varchar(45) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '修改人',
  `modified_date` datetime DEFAULT NULL COMMENT '修改时间',
  `deleted` varchar(1) COLLATE utf8mb4_bin DEFAULT 'n' COMMENT '删除标记：n-未删除，y-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_code` (`code`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='客户表';

