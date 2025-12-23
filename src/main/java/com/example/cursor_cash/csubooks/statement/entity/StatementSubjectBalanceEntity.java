package com.example.cursor_cash.csubooks.statement.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 科目余额表实体
 * 对应表：statement_subject_balance
 */
@Entity
@Table(name = "statement_subject_balance")
@Data
@EqualsAndHashCode(callSuper = false)
public class StatementSubjectBalanceEntity {
    
    @Id
    @Column(name = "id", length = 45)
    private String id;
    
    /**
     * 账套ID
     */
    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;
    
    /**
     * 报表期间（如：2025-03）
     */
    @Column(name = "year_period", length = 7, nullable = false)
    private String yearPeriod;
    
    /**
     * 报表周期（如：month、quarter、year、halfYear）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "period_type", nullable = false, length = 20)
    private PeriodType periodType;
    
    /**
     * 科目ID
     */
    @Column(name = "subject_id", length = 45, nullable = false)
    private String subjectId;
    
    /**
     * 科目编码
     */
    @Column(name = "subject_code", length = 50)
    private String subjectCode;
    
    /**
     * 科目名称
     */
    @Column(name = "subject_name", length = 200)
    private String subjectName;
    
    /**
     * 期初借方
     */
    @Column(name = "opening_debit", precision = 18, scale = 2)
    private BigDecimal openingDebit = BigDecimal.ZERO;
    
    /**
     * 期初贷方
     */
    @Column(name = "opening_credit", precision = 18, scale = 2)
    private BigDecimal openingCredit = BigDecimal.ZERO;
    
    /**
     * 本期借方
     */
    @Column(name = "current_debit", precision = 18, scale = 2)
    private BigDecimal currentDebit = BigDecimal.ZERO;
    
    /**
     * 本期贷方
     */
    @Column(name = "current_credit", precision = 18, scale = 2)
    private BigDecimal currentCredit = BigDecimal.ZERO;
    
    /**
     * 期末借方
     */
    @Column(name = "ending_debit", precision = 18, scale = 2)
    private BigDecimal endingDebit = BigDecimal.ZERO;
    
    /**
     * 期末贷方
     */
    @Column(name = "ending_credit", precision = 18, scale = 2)
    private BigDecimal endingCredit = BigDecimal.ZERO;
    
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
     * 报表周期枚举
     */
    public enum PeriodType {
        month, quarter, year, halfYear
    }
    
    @PrePersist
    protected void onCreate() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
        if (deleted == null) {
            deleted = "n";
        }
        if (openingDebit == null) {
            openingDebit = BigDecimal.ZERO;
        }
        if (openingCredit == null) {
            openingCredit = BigDecimal.ZERO;
        }
        if (currentDebit == null) {
            currentDebit = BigDecimal.ZERO;
        }
        if (currentCredit == null) {
            currentCredit = BigDecimal.ZERO;
        }
        if (endingDebit == null) {
            endingDebit = BigDecimal.ZERO;
        }
        if (endingCredit == null) {
            endingCredit = BigDecimal.ZERO;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
    }
}



