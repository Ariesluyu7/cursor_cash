package com.example.cursor_cash.csubooks.purchase.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购订单明细实体
 * 对应表：purchase_order_item
 */
@Entity
@Table(name = "purchase_order_item")
@Data
@EqualsAndHashCode(callSuper = false)
public class PurchaseOrderItemEntity {
    
    @Id
    @Column(name = "id", length = 45)
    private String id;
    
    /**
     * 订单ID
     */
    @Column(name = "order_id", length = 45, nullable = false)
    private String orderId;
    
    /**
     * 行号
     */
    @Column(name = "item_no", nullable = false)
    private Integer itemNo;
    
    /**
     * 商品名称
     */
    @Column(name = "product_name", length = 200)
    private String productName;
    
    /**
     * 商品编码
     */
    @Column(name = "product_code", length = 50)
    private String productCode;
    
    /**
     * 规格型号
     */
    @Column(name = "specification", length = 200)
    private String specification;
    
    /**
     * 单位
     */
    @Column(name = "unit", length = 20)
    private String unit;
    
    /**
     * 数量
     */
    @Column(name = "quantity", precision = 18, scale = 2)
    private BigDecimal quantity = BigDecimal.ZERO;
    
    /**
     * 单价
     */
    @Column(name = "unit_price", precision = 18, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;
    
    /**
     * 金额
     */
    @Column(name = "amount", precision = 18, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO;
    
    /**
     * 税率（%）
     */
    @Column(name = "tax_rate", precision = 5, scale = 2)
    private BigDecimal taxRate = BigDecimal.ZERO;
    
    /**
     * 税额
     */
    @Column(name = "tax_amount", precision = 18, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    /**
     * 含税金额
     */
    @Column(name = "amount_with_tax", precision = 18, scale = 2)
    private BigDecimal amountWithTax = BigDecimal.ZERO;
    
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
        if (quantity == null) {
            quantity = BigDecimal.ZERO;
        }
        if (unitPrice == null) {
            unitPrice = BigDecimal.ZERO;
        }
        if (amount == null) {
            amount = BigDecimal.ZERO;
        }
        if (taxRate == null) {
            taxRate = BigDecimal.ZERO;
        }
        if (taxAmount == null) {
            taxAmount = BigDecimal.ZERO;
        }
        if (amountWithTax == null) {
            amountWithTax = BigDecimal.ZERO;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
    }
}

