package com.example.cursor_cash.csubooks.purchase.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 采购订单新增/编辑 DTO
 */
@Data
public class PurchaseOrderChangeDto {
    
    private String id;
    
    private String bookId;
    
    private String supplierId;
    
    private String supplierName;
    
    private LocalDate orderDate;
    
    private LocalDate expectedDate;
    
    private String currency;
    
    private String paymentMethod;
    
    private String paymentTerm;
    
    private String deliveryAddress;
    
    private String remark;
    
    private Integer status;
    
    private BigDecimal totalAmount;
    
    private BigDecimal taxAmount;
    
    private BigDecimal amountWithTax;
    
    /**
     * 订单明细列表
     */
    private List<PurchaseOrderItemChangeDto> items;
}

