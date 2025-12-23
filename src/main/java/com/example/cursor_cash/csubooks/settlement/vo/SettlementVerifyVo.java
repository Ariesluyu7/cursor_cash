package com.example.cursor_cash.csubooks.settlement.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 结账验证 VO
 */
@Data
@AllArgsConstructor
public class SettlementVerifyVo {
    
    private Integer id;
    
    private String item;
    
    private Boolean result;
    
    private Boolean warning;
}

