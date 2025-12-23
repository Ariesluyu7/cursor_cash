package com.example.cursor_cash.csubooks.purchase.dto;

import lombok.Data;

/**
 * 供应商分页查询 DTO
 */
@Data
public class SupplierPageDto {
    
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

