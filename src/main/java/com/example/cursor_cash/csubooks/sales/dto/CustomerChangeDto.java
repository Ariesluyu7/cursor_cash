package com.example.cursor_cash.csubooks.sales.dto;

import lombok.Data;

/**
 * 客户新增/编辑 DTO
 */
@Data
public class CustomerChangeDto {
    
    private String id;
    
    private String bookId;
    
    private String name;
    
    private String code;
    
    private String contactPerson;
    
    private String contactPhone;
    
    private String contactEmail;
    
    private String address;
    
    private String taxNumber;
    
    private String bankName;
    
    private String bankAccount;
    
    private String remark;
    
    private Integer status;
}

