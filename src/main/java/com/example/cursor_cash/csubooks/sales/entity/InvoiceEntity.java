package com.example.cursor_cash.csubooks.sales.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 发票实体
 * 对应表：invoice
 */
@Entity
@Table(name = "invoice")
@Data
@EqualsAndHashCode(callSuper = false)
public class InvoiceEntity {
    
    @Id
    @Column(name = "id", length = 45)
    private String id;
    
    /**
     * 账套ID
     */
    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;
    
    /**
     * 发票编号
     */
    @Column(name = "invoice_no", length = 50, unique = true)
    private String invoiceNo;
    
    /**
     * 客户ID
     */
    @Column(name = "customer_id", length = 45, nullable = false)
    private String customerId;
    
    /**
     * 客户名称
     */
    @Column(name = "customer_name", length = 200, nullable = false)
    private String customerName;
    
    /**
     * 发票日期
     */
    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;
    
    /**
     * 发票总金额
     */
    @Column(name = "total_amount", precision = 18, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;
    
    /**
     * 税额
     */
    @Column(name = "tax_amount", precision = 18, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    /**
     * 含税总金额
     */
    @Column(name = "amount_with_tax", precision = 18, scale = 2)
    private BigDecimal amountWithTax = BigDecimal.ZERO;
    
    /**
     * 币种
     */
    @Column(name = "currency", length = 10)
    private String currency = "CNY";
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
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
        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }
        if (taxAmount == null) {
            taxAmount = BigDecimal.ZERO;
        }
        if (amountWithTax == null) {
            amountWithTax = BigDecimal.ZERO;
        }
        if (currency == null) {
            currency = "CNY";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
    }
}

