package com.example.cursor_cash.csubooks.journal.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 日记账-账户实体
 * 对应表：journal_account
 */
@Entity
@Table(name = "journal_account")
@Data
@EqualsAndHashCode(callSuper = false)
public class JournalAccountEntity {
    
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
    
    @Column(name = "acc_code", length = 50)
    private String accCode;
    
    @Column(name = "acc_name", length = 50)
    private String accName;
    
    @Column(name = "subject_id", length = 50)
    private String subjectId;
    
    @Column(name = "currency", length = 10)
    private String currency;
    
    @Column(name = "bank_no", length = 30)
    private String bankNo;
    
    @Column(name = "bank", length = 100)
    private String bank;
    
    @Column(name = "sort_index")
    private Integer sortIndex;
    
    /**
     * 期初余额
     */
    @Column(name = "opening_balance", precision = 10, scale = 2)
    private BigDecimal openingBalance = BigDecimal.ZERO;
    
    /**
     * 可用余额
     */
    @Column(name = "balance", precision = 10, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Column(name = "description", length = 200)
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
    
    @PrePersist
    protected void onCreate() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
        if (deleted == null) {
            deleted = "n";
        }
        if (openingBalance == null) {
            openingBalance = BigDecimal.ZERO;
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



