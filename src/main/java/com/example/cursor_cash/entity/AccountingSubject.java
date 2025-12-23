package com.example.cursor_cash.entity;

import javax.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 会计科目实体类
 */
@Entity
@Table(name = "accounting_subjects")
@Data
@EqualsAndHashCode(callSuper = false)
public class AccountingSubject {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 20)
    private String code;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private AccountingSubject parent;
    
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AccountingSubject> children;
    
    @Column(nullable = false)
    private Integer level = 1;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubjectCategory category;
    
    @Enumerated(EnumType.STRING)
    private SubjectSubCategory subCategory;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "balance_direction", nullable = false)
    private BalanceDirection balanceDirection = BalanceDirection.DEBIT;
    
    @Column(name = "is_leaf", nullable = false)
    private Boolean isLeaf = true;
    
    @Column(nullable = false)
    private Boolean status = true;
    
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 非持久化字段，用于计算余额
    @Transient
    private BigDecimal balance = BigDecimal.ZERO;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * 科目类别枚举
     */
    public enum SubjectCategory {
        ASSET("资产"),
        LIABILITY("负债"),
        EQUITY("所有者权益"),
        REVENUE("收入"),
        EXPENSE("费用");
        
        private final String description;
        
        SubjectCategory(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 科目子类别枚举
     */
    public enum SubjectSubCategory {
        // 资产子类别
        CURRENT_ASSET("流动资产"),
        NON_CURRENT_ASSET("非流动资产"),
        
        // 负债子类别
        CURRENT_LIABILITY("流动负债"),
        NON_CURRENT_LIABILITY("非流动负债"),
        
        // 所有者权益子类别
        CAPITAL("资本"),
        PROFIT("利润"),
        
        // 收入子类别
        OPERATING_REVENUE("营业收入"),
        OTHER_REVENUE("其他收入"),
        NON_OPERATING_REVENUE("营业外收入"),
        
        // 费用子类别
        OPERATING_EXPENSE("营业费用"),
        OTHER_EXPENSE("其他费用"),
        NON_OPERATING_EXPENSE("营业外支出");
        
        private final String description;
        
        SubjectSubCategory(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 余额方向枚举
     */
    public enum BalanceDirection {
        DEBIT("借方"),
        CREDIT("贷方");
        
        private final String description;
        
        BalanceDirection(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
