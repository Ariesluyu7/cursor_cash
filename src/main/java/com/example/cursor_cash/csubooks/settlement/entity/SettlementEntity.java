package com.example.cursor_cash.csubooks.settlement.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 结账记录实体
 * 对应表：settlement
 */
@Entity
@Table(name = "settlement")
@Data
@EqualsAndHashCode(callSuper = false)
public class SettlementEntity {
    
    @Id
    @Column(name = "id", length = 45)
    private String id;
    
    /**
     * 账套ID
     */
    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;
    
    /**
     * 所属年份
     */
    @Column(name = "year", nullable = false)
    private Integer year;
    
    /**
     * 账期（如：2025-03）
     */
    @Column(name = "year_period", length = 7, nullable = false)
    private String yearPeriod;
    
    /**
     * 期末余额
     */
    @Column(name = "ending_balance", precision = 18, scale = 2)
    private BigDecimal endingBalance;
    
    /**
     * 状态：0-未结账，1-已结账
     */
    @Column(name = "status", nullable = false)
    private Integer status = 0;
    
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
    
    @PrePersist
    protected void onCreate() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
        if (deleted == null) {
            deleted = "n";
        }
        if (status == null) {
            status = 0;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
    }
}

