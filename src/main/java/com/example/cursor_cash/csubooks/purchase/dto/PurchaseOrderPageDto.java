package com.example.cursor_cash.csubooks.purchase.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 采购订单分页查询 DTO
 */
@Data
public class PurchaseOrderPageDto {
    
    private String bookId;
    
    private String orderNo;
    
    private String supplierId;
    
    private String supplierName;
    
    private LocalDate orderDateStart;
    
    private LocalDate orderDateEnd;
    
    private Integer status;
    
    /**
     * 页码（从1开始）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 20;
}

