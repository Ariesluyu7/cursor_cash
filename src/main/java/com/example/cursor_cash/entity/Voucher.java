package com.example.cursor_cash.entity;

import javax.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 凭证实体类
 */
@Entity
@Table(name = "vouchers")
@Data
@EqualsAndHashCode(callSuper = false)
public class Voucher {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "voucher_no", unique = true, nullable = false, length = 50)
    private String voucherNo;
    
    @Column(name = "voucher_date", nullable = false)
    private LocalDate voucherDate;
    
    @Column(length = 500)
    private String summary;
    
    @Column(name = "total_debit", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalDebit = BigDecimal.ZERO;
    
    @Column(name = "total_credit", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalCredit = BigDecimal.ZERO;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VoucherStatus status = VoucherStatus.PENDING;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id")
    private User approver;
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    @Column(name = "attachment_url", length = 500)
    private String attachmentUrl;
    
    @OneToMany(mappedBy = "voucher", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<com.example.cursor_cash.entity.VoucherDetail> details;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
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
     * 检查借贷是否平衡
     */
    public boolean isBalanced() {
        return totalDebit.compareTo(totalCredit) == 0;
    }
    
    /**
     * 凭证状态枚举
     */
    public enum VoucherStatus {
        PENDING("待审核"),
        APPROVED("已审核"),
        CLOSED("已结转");
        
        private final String description;
        
        VoucherStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
