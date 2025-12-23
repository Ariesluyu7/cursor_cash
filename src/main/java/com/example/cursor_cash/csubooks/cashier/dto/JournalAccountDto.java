package com.example.cursor_cash.csubooks.cashier.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 日记账账户 DTO
 */
@Data
public class JournalAccountDto {
    
    private String id;
    
    private String bookId;
    
    /**
     * 账户类型：cash-现金，deposit-银行
     */
    private String category;
    
    private String remark;
    
    private String accCode;
    
    private String accName;
    
    private String subjectId;
    
    private String currency;
    
    private String bankNo;
    
    private String bank;
    
    private Integer sortIndex;
    
    /**
     * 账户余额
     */
    private BigDecimal balance;
    
    private String description;
}

