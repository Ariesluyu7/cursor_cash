package com.example.cursor_cash.csubooks.cashier.dto;

import lombok.Data;

/**
 * 日记账汇总分页查询 DTO
 */
@Data
public class JournalSummaryPageDto {
    
    private String bookId;
    
    /**
     * 年度N期（如：202501）
     */
    private Integer yearPeriod;
    
    private String yearPeriodPicker;
    
    private Integer years;
    
    private Integer periods;
    
    private String accCode;
    
    private String accName;
    
    /**
     * 页码（从1开始）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 20;
}

