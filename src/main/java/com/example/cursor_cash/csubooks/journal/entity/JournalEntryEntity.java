package com.example.cursor_cash.csubooks.journal.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 日记账实体
 * 对应表：journal_entry
 */
@Entity
@Table(name = "journal_entry")
@Data
@EqualsAndHashCode(callSuper = false)
public class JournalEntryEntity {
    
    @Id
    @Column(name = "id", length = 50)
    private String id;
    
    @Column(name = "book_id", length = 50)
    private String bookId;
    
    /**
     * 账户类型：现金cash  银行deposit
     */
    @Column(name = "category", length = 45)
    private String category;
    
    @Column(name = "remark", length = 500)
    private String remark;
    
    @Column(name = "acc_id", length = 45)
    private String accId;
    
    @Column(name = "acc_code", length = 45)
    private String accCode;
    
    @Column(name = "acc_name", length = 45)
    private String accName;
    
    @Column(name = "subject_id", length = 45)
    private String subjectId;
    
    @Column(name = "voucher_id", length = 45)
    private String voucherId;
    
    /**
     * 方向收入和支出，  I或E，Income and Expenditure，O为期初
     */
    @Column(name = "direction", length = 1)
    private String direction;
    
    @Column(name = "income", precision = 10, scale = 2)
    private BigDecimal income;
    
    @Column(name = "expenditure", precision = 10, scale = 2)
    private BigDecimal expenditure;
    
    /**
     * 本次记账后余额
     */
    @Column(name = "balance", precision = 10, scale = 2)
    private BigDecimal balance;
    
    @Column(name = "description", length = 200)
    private String description;
    
    /**
     * 交易日期
     */
    @Column(name = "trade_date")
    private LocalDateTime tradeDate;
    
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
        if (tradeDate == null) {
            tradeDate = LocalDateTime.now();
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



