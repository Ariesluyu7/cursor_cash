package com.example.cursor_cash.csubooks.sales.dto;

import lombok.Data;

/**
 * 客户分页查询 DTO
 */
@Data
public class CustomerPageDto {
    
    private String bookId;
    
    private String name;
    
    private String code;
    
    private String contactPerson;
    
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

