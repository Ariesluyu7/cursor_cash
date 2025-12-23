package com.example.cursor_cash.csubooks.sales.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 发票新增/编辑 DTO
 */
@Data
public class InvoiceChangeDto {
    
    private String id;
    
    private String bookId;
    
    private String customerId;
    
    private String customerName;
    
    private LocalDate invoiceDate;
    
    private String currency;
    
    private String remark;
    
    private BigDecimal totalAmount;
    
    private BigDecimal taxAmount;
    
    private BigDecimal amountWithTax;
    
    /**
     * 发票明细列表
     */
    private List<InvoiceItemChangeDto> items;
}

