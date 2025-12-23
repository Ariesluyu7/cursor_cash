package com.example.cursor_cash.csubooks.cashier.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 日记账汇总实体
 * 对应表：journal_summary
 */
@Entity
@Table(name = "journal_summary")
@Data
@EqualsAndHashCode(callSuper = false)
public class JournalSummaryEntity {
    
    @Id
    @Column(name = "id", length = 45)
    private String id;
    
    /**
     * 账套ID
     */
    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;
    
    /**
     * 年度N期（如：202501）
     */
    @Column(name = "year_period", nullable = false)
    private Integer yearPeriod;
    
    /**
     * 年度
     */
    @Column(name = "years", nullable = false)
    private Integer years;
    
    /**
     * 第*期
     */
    @Column(name = "periods", nullable = false)
    private Integer periods;
    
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
    @Column(name = "acc_name", length = 200)
    private String accName;
    
    /**
     * 币种
     */
    @Column(name = "currency", length = 10)
    private String currency = "CNY";
    
    /**
     * 期初余额
     */
    @Column(name = "opening_balance", precision = 18, scale = 2)
    private BigDecimal openingBalance = BigDecimal.ZERO;
    
    /**
     * 期末余额
     */
    @Column(name = "closing_balance", precision = 18, scale = 2)
    private BigDecimal closingBalance = BigDecimal.ZERO;
    
    /**
     * 收入
     */
    @Column(name = "income", precision = 18, scale = 2)
    private BigDecimal income = BigDecimal.ZERO;
    
    /**
     * 支出
     */
    @Column(name = "expenditure", precision = 18, scale = 2)
    private BigDecimal expenditure = BigDecimal.ZERO;
    
    /**
     * 年初到本月收入
     */
    @Column(name = "year_income", precision = 18, scale = 2)
    private BigDecimal yearIncome = BigDecimal.ZERO;
    
    /**
     * 年初到本月支出
     */
    @Column(name = "year_expenditure", precision = 18, scale = 2)
    private BigDecimal yearExpenditure = BigDecimal.ZERO;
    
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
        if (currency == null) {
            currency = "CNY";
        }
        if (openingBalance == null) {
            openingBalance = BigDecimal.ZERO;
        }
        if (closingBalance == null) {
            closingBalance = BigDecimal.ZERO;
        }
        if (income == null) {
            income = BigDecimal.ZERO;
        }
        if (expenditure == null) {
            expenditure = BigDecimal.ZERO;
        }
        if (yearIncome == null) {
            yearIncome = BigDecimal.ZERO;
        }
        if (yearExpenditure == null) {
            yearExpenditure = BigDecimal.ZERO;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
    }
}

