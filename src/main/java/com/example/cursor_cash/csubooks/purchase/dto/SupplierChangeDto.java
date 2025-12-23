package com.example.cursor_cash.csubooks.purchase.dto;

import lombok.Data;

/**
 * 供应商新增/编辑 DTO
 */
@Data
public class SupplierChangeDto {
    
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

