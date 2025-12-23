package com.example.cursor_cash.csubooks.settlement.dto;

import lombok.Data;

/**
 * 结账分页查询 DTO
 */
@Data
public class SettlementPageDto {
    
    private String bookId;
    
    private Integer year;
    
    /**
     * 页码（从1开始）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 20;
}

