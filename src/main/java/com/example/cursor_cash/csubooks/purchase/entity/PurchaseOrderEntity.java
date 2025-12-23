package com.example.cursor_cash.csubooks.purchase.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购订单实体
 * 对应表：purchase_order
 */
@Entity
@Table(name = "purchase_order")
@Data
@EqualsAndHashCode(callSuper = false)
public class PurchaseOrderEntity {
    
    @Id
    @Column(name = "id", length = 45)
    private String id;
    
    /**
     * 订单编号
     */
    @Column(name = "order_no", length = 50, unique = true)
    private String orderNo;
    
    /**
     * 账套ID
     */
    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;
    
    /**
     * 供应商ID
     */
    @Column(name = "supplier_id", length = 45, nullable = false)
    private String supplierId;
    
    /**
     * 供应商名称
     */
    @Column(name = "supplier_name", length = 200, nullable = false)
    private String supplierName;
    
    /**
     * 订单日期
     */
    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;
    
    /**
     * 预计到货日期
     */
    @Column(name = "expected_date")
    private LocalDate expectedDate;
    
    /**
     * 订单总金额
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
     * 付款方式
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;
    
    /**
     * 付款条件
     */
    @Column(name = "payment_term", length = 50)
    private String paymentTerm;
    
    /**
     * 交货地址
     */
    @Column(name = "delivery_address", length = 500)
    private String deliveryAddress;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 订单状态：0-草稿，1-已提交，2-已审核，3-已发货，4-已完成，5-已取消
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

