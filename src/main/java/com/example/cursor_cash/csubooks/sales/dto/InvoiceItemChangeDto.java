package com.example.cursor_cash.csubooks.sales.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 发票明细新增/编辑 DTO
 */
@Data
public class InvoiceItemChangeDto {
    
    private String id;
    
    private Integer itemNo;
    
    private String description;
    
    private String revenueSubjectId;
    
    private String revenueSubjectName;
    
    private BigDecimal unitPrice;
    
    private BigDecimal quantity;
    
    private BigDecimal amount;
    
    private BigDecimal taxRate;
    
    private BigDecimal taxAmount;
    
    private BigDecimal amountWithTax;
    
    private String remark;
}

