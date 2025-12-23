package com.example.cursor_cash.csubooks.statement.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 资产负债表实体
 * 对应表：statement_balance_sheet
 */
@Entity
@Table(name = "statement_balance_sheet")
@Data
@EqualsAndHashCode(callSuper = false)
public class StatementBalanceSheetEntity {
    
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
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
    }
}



