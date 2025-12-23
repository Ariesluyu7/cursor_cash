package com.example.cursor_cash.csubooks.purchase.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 采购订单明细新增/编辑 DTO
 */
@Data
public class PurchaseOrderItemChangeDto {
    
    private String id;
    
    private Integer itemNo;
    
    private String productName;
    
    private String productCode;
    
    private String specification;
    
    private String unit;
    
    private BigDecimal quantity;
    
    private BigDecimal unitPrice;
    
    private BigDecimal amount;
    
    private BigDecimal taxRate;
    
    private BigDecimal taxAmount;
    
    private BigDecimal amountWithTax;
    
    private String remark;
}

