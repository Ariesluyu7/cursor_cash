package com.example.cursor_cash.csubooks.cashier.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 日记账分录 DTO
 */
@Data
public class JournalEntryDto {
    
    private String id;
    
    private String bookId;
    
    /**
     * 账户类型：cash-现金，deposit-银行
     */
    private String category;
    
    private String remark;
    
    private String accId;
    
    private String accCode;
    
    private String accName;
    
    private String subjectId;
    
    private String voucherId;
    
    /**
     * 方向：I-收入，E-支出，O-期初
     */
    private String direction;
    
    private BigDecimal income;
    
    private BigDecimal expenditure;
    
    private BigDecimal balance;
    
    private LocalDateTime tradeDate;
    
    private String description;
}

