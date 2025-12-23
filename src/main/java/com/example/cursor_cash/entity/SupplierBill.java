package com.example.cursor_cash.entity;

import javax.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 供应商账单实体类
 */
@Entity
@Table(name = "supplier_bills")
@Data
@EqualsAndHashCode(callSuper = false)
public class SupplierBill {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;
    
    @Column(name = "bill_no", nullable = false, length = 50)
    private String billNo;
    
    @Column(name = "bill_date", nullable = false)
    private LocalDate billDate;
    
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    
    @Column(name = "bill_type", length = 50)
    private String billType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;
    
    @Column(name = "paid_amount", precision = 15, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;
    
    @Column(length = 500)
    private String remark;
    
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
     * 获取未付金额
     */
    public BigDecimal getUnpaidAmount() {
        return amount.subtract(paidAmount);
    }
    
    /**
     * 检查是否已付清
     */
    public boolean isPaid() {
        return paidAmount.compareTo(amount) >= 0;
    }
    
    /**
     * 付款状态枚举
     */
    public enum PaymentStatus {
        UNPAID("未付"),
        PARTIAL("部分付款"),
        PAID("已付清");
        
        private final String description;
        
        PaymentStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
