package com.example.cursor_cash.csubooks.statement.dto;

import lombok.Data;

import java.util.List;

/**
 * 财务报表查询参数对象
 */
@Data
public class StatementParamsDto {
    
    /**
     * 账套ID
     */
    private String bookId;
    
    /**
     * 统计类型：year、quarter、month、halfYear
     */
    private String periodType;
    
    /**
     * 查询日期：月（yyyy-MM）、季度（yyyy Q[1,2,3,4]）、半年（yyyy H[1,2]）、年（yyyy）
     */
    private String reportDate;
    
    /**
     * 报表日期（用于现金流量表）
     */
    private String reportDateStr;
    
    /**
     * 科目编码过滤
     */
    private List<String> subjectCodes;
}



