package com.example.cursor_cash.csubooks.voucher.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 凭证实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "voucher")
public class VoucherEntity {

    @Id
    @Column(length = 45)
    private String id;

    /** 凭证字，例如 “记” */
    @Column(length = 32, nullable = false)
    private String word;

    /** 字头：“收”、“付”、“转”等 */
    @Column(name = "word_head", length = 8, nullable = false)
    private String wordHead;

    /** 号码 */
    @Column(name = "word_num", nullable = false)
    private Integer wordNum;

    /** 所属账套 */
    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;

    /** 公司ID */
    @Column(name = "company_id", length = 45)
    private String companyId;

    /** 公司名称 */
    @Column(name = "company_name", length = 128, nullable = false)
    private String companyName;

    /** 备注 */
    @Column(length = 128)
    private String remark;

    /** 附单据数量 */
    @Column(name = "receipt_num", nullable = false)
    private Integer receiptNum = 0;

    /** 借方总金额（元） */
    @Column(name = "debit_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal debitAmount = BigDecimal.ZERO;

    /** 贷方总金额（元） */
    @Column(name = "credit_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal creditAmount = BigDecimal.ZERO;

    /** 年份 */
    @Column(name = "voucher_year", nullable = false)
    private Integer voucherYear;

    /** 月份 */
    @Column(name = "voucher_month", nullable = false)
    private Integer voucherMonth;

    /** 业务日期 */
    @Column(name = "voucher_date", nullable = false)
    private LocalDate voucherDate;

    /** 是否结转损益 y/n */
    @Column(name = "carry_forward", length = 1, nullable = false)
    private String carryForward = "n";

    /** 审核信息 */
    @Column(name = "audit_member_id", length = 45)
    private String auditMemberId;
    @Column(name = "audit_member_name", length = 64)
    private String auditMemberName;
    @Column(name = "audit_date")
    private java.time.LocalDateTime auditDate;

    /** 过账信息 */
    @Column(name = "sender_id", length = 45)
    private String senderId;
    @Column(name = "sender_name", length = 64)
    private String senderName;
    @Column(name = "sender_date")
    private java.time.LocalDateTime senderDate;

    /** 主管信息 */
    @Column(name = "manager_id", length = 45)
    private String managerId;
    @Column(name = "manager_name", length = 64)
    private String managerName;
    @Column(name = "manager_date")
    private java.time.LocalDateTime managerDate;

    /** 状态：draft/reviewing/completed/rejected/cancelled */
    @Column(length = 20, nullable = false)
    private String status = "draft";

    /** 逻辑删除标记 */
    @Column(length = 1, nullable = false)
    private String deleted = "n";
}



