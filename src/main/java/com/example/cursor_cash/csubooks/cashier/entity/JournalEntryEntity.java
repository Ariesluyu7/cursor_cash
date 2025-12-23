package com.example.cursor_cash.csubooks.cashier.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 日记账分录实体
 * 对应表：journal_entry
 */
@Entity
@Table(name = "journal_entry")
@Data
@EqualsAndHashCode(callSuper = false)
public class JournalEntryEntity {
    
    @Id
    @Column(name = "id", length = 45)
    private String id;
    
    /**
     * 账套ID
     */
    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;
    
    /**
     * 账户类型：cash-现金，deposit-银行
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20, nullable = false)
    private AccountCategory category;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 账户ID
     */
    @Column(name = "acc_id", length = 45, nullable = false)
    private String accId;
    
    /**
     * 账户编码
     */
    @Column(name = "acc_code", length = 50)
    private String accCode;
    
    /**
     * 账户名称
     */
    @Column(name = "acc_name", length = 200)
    private String accName;
    
    /**
     * 科目ID
     */
    @Column(name = "subject_id", length = 45)
    private String subjectId;
    
    /**
     * 凭证ID
     */
    @Column(name = "voucher_id", length = 45)
    private String voucherId;
    
    /**
     * 方向：I-收入，E-支出，O-期初
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "direction", length = 1, nullable = false)
    private EntryDirection direction;
    
    /**
     * 收入金额
     */
    @Column(name = "income", precision = 18, scale = 2)
    private BigDecimal income = BigDecimal.ZERO;
    
    /**
     * 支出金额
     */
    @Column(name = "expenditure", precision = 18, scale = 2)
    private BigDecimal expenditure = BigDecimal.ZERO;
    
    /**
     * 余额
     */
    @Column(name = "balance", precision = 18, scale = 2, nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;
    
    /**
     * 交易时间
     */
    @Column(name = "trade_date", nullable = false)
    private LocalDateTime tradeDate;
    
    /**
     * 描述
     */
    @Column(name = "description", length = 500)
    private String description;
    
    @Column(name = "created_by", length = 45)
    private String createdBy;
    
    @Column(name = "created_date")
    private LocalDateTime createdDate;
    
    @Column(name = "modified_by", length = 45)
    private String modifiedBy;
    
    @Column(name = "modified_date")
    private LocalDateTime modifiedDate;
    
    /**
     * 删除标记：n-未删除，y-已删除
     */
    @Column(name = "deleted", length = 1)
    private String deleted = "n";
    
    /**
     * 账户类型枚举
     */
    public enum AccountCategory {
        cash, deposit
    }
    
    /**
     * 分录方向枚举
     */
    public enum EntryDirection {
        I, E, O
    }
    
    @PrePersist
    protected void onCreate() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
        if (tradeDate == null) {
            tradeDate = LocalDateTime.now();
        }
        if (deleted == null) {
            deleted = "n";
        }
        if (income == null) {
            income = BigDecimal.ZERO;
        }
        if (expenditure == null) {
            expenditure = BigDecimal.ZERO;
        }
        if (balance == null) {
            balance = BigDecimal.ZERO;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
    }
}

