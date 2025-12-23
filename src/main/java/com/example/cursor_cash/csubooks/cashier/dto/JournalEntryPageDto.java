package com.example.cursor_cash.csubooks.cashier.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日记账分录分页查询 DTO
 */
@Data
public class JournalEntryPageDto {
    
    private String bookId;
    
    private String accCode;
    
    private String accName;
    
    private String remark;
    
    private String accId;
    
    private LocalDateTime startDate;
    
    private LocalDateTime endDate;
    
    /**
     * 页码（从1开始）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 20;
}

