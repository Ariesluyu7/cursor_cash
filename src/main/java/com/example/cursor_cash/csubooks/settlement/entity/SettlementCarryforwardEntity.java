package com.example.cursor_cash.csubooks.settlement.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 期末结转记录实体
 * 对应表：settlement_carryforward
 */
@Entity
@Table(name = "settlement_carryforward")
@Data
@EqualsAndHashCode(callSuper = false)
public class SettlementCarryforwardEntity {
    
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
     * 凭证ID
     */
    @Column(name = "voucher_id", length = 45)
    private String voucherId;
    
    /**
     * 凭证模板ID
     */
    @Column(name = "voucher_template_id", length = 45)
    private String voucherTemplateId;
    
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
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
    }
}

