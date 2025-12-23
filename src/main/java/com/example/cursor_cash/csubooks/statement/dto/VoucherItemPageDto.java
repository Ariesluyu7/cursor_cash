package com.example.cursor_cash.csubooks.statement.dto;

import lombok.Data;

/**
 * 凭证明细分页查询对象（用于明细账查询）
 */
@Data
public class VoucherItemPageDto extends StatementParamsDto {
    
    /**
     * 凭证ID
     */
    private String voucherId;
    
    /**
     * 摘要
     */
    private String summary;
    
    /**
     * 会计科目ID
     */
    private String subjectId;
    
    /**
     * 科目编号
     */
    private String subjectCode;
    
    /**
     * 所属期间范围
     */
    private String[] belongDateRange;
    
    /**
     * 页码（从1开始）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 20;
}



