package com.example.cursor_cash.csubooks.sales.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 发票分页查询 DTO
 */
@Data
public class InvoicePageDto {
    
    private String bookId;
    
    private String invoiceNo;
    
    private String customerId;
    
    private String customerName;
    
    private LocalDate invoiceDateStart;
    
    private LocalDate invoiceDateEnd;
    
    /**
     * 页码（从1开始）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 20;
}

