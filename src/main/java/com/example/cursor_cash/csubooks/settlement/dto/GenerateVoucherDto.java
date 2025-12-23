package com.example.cursor_cash.csubooks.settlement.dto;

import lombok.Data;

import java.util.List;

/**
 * 生成凭证 DTO（用于期末处理）
 */
@Data
public class GenerateVoucherDto {
    
    private String bookId;
    
    private String yearPeriod;
    
    private List<String> voucherTemplateIds;
}

