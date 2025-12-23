package com.example.cursor_cash.csubooks.cashier.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 日记账汇总 DTO
 */
@Data
public class JournalSummaryDto {
    
    private String id;
    
    private String bookId;
    
    /**
     * 年度N期（如：202501）
     */
    private Integer yearPeriod;
    
    private String yearPeriodPicker;
    
    private String yearPeriodStart;
    
    private Integer years;
    
    private Integer periods;
    
    /**
     * 账户类型：cash-现金，deposit-银行
     */
    private String category;
    
    private String accCode;
    
    private String accName;
    
    private String currency;
    
    private BigDecimal openingBalance;
    
    private BigDecimal closingBalance;
    
    private BigDecimal income;
    
    private BigDecimal expenditure;
    
    private String description;
}

