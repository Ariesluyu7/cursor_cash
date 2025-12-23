package com.example.cursor_cash.csubooks.statement.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 现金流量表实体
 * 对应表：statement_cash_flow
 */
@Entity
@Table(name = "statement_cash_flow")
@Data
@EqualsAndHashCode(callSuper = false)
public class StatementCashFlowEntity {
    
    @Id
    @Column(name = "id", length = 45)
    private String id;
    
    /**
     * 报表日期（期末日期）
     */
    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;
    
    /**
     * 报表周期（如：month、quarter、year、halfYear）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "period_type", nullable = false, length = 20)
    private PeriodType periodType;
    
    /**
     * 排序序号
     */
    @Column(name = "sort_index")
    private Integer sortIndex = 10;
    
    /**
     * 财务项目的名称
     */
    @Column(name = "item_name", length = 255)
    private String itemName;
    
    /**
     * 财务项目的code
     */
    @Column(name = "item_code", length = 32)
    private String itemCode;
    
    /**
     * 本年累计金额
     */
    @Column(name = "current_amount", precision = 18, scale = 2)
    private BigDecimal currentAmount;
    
    /**
     * 本月金额
     */
    @Column(name = "monthly_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal monthlyAmount = BigDecimal.ZERO;
    
    /**
     * 账套ID
     */
    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;
    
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
        if (monthlyAmount == null) {
            monthlyAmount = BigDecimal.ZERO;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
    }
}



