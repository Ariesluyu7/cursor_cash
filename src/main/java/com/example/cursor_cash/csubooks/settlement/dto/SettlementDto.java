package com.example.cursor_cash.csubooks.settlement.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 结账 DTO
 */
@Data
public class SettlementDto {
    
    private String id;
    
    private String bookId;
    
    private Integer year;
    
    private String yearPeriod;
    
    private BigDecimal endingBalance;
    
    private Integer status;
}

