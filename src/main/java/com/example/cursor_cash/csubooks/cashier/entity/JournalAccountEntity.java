package com.example.cursor_cash.csubooks.cashier.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 日记账账户实体
 * 对应表：journal_account
 */
@Entity
@Table(name = "journal_account")
@Data
@EqualsAndHashCode(callSuper = false)
public class JournalAccountEntity {
    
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
     * 账户编码
     */
    @Column(name = "acc_code", length = 50)
    private String accCode;
    
    /**
     * 账户名称
     */
    @Column(name = "acc_name", length = 200, nullable = false)
    private String accName;
    
    /**
     * 科目ID
     */
    @Column(name = "subject_id", length = 45)
    private String subjectId;
    
    /**
     * 币种
     */
    @Column(name = "currency", length = 10)
    private String currency = "CNY";
    
    /**
     * 银行账号
     */
    @Column(name = "bank_no", length = 50)
    private String bankNo;
    
    /**
     * 银行名称
     */
    @Column(name = "bank", length = 200)
    private String bank;
    
    /**
     * 排序序号
     */
    @Column(name = "sort_index")
    private Integer sortIndex = 0;
    
    /**
     * 期初余额
     */
    @Column(name = "opening_balance", precision = 18, scale = 2)
    private BigDecimal openingBalance = BigDecimal.ZERO;
    
    /**
     * 可用余额
     */
    @Column(name = "balance", precision = 18, scale = 2, nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;
    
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
    
    @PrePersist
    protected void onCreate() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
        if (deleted == null) {
            deleted = "n";
        }
        if (balance == null) {
            balance = BigDecimal.ZERO;
        }
        if (openingBalance == null) {
            openingBalance = BigDecimal.ZERO;
        }
        if (sortIndex == null) {
            sortIndex = 0;
        }
        if (currency == null) {
            currency = "CNY";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
    }
}

