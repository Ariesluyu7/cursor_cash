package com.example.cursor_cash.csubooks.settlement.vo;

import lombok.Data;

/**
 * 期末结转 VO
 */
@Data
public class SettlementCarryforwardVo {
    
    private String id;
    
    private String voucherTemplateId;
    
    private String voucherTemplateName;
    
    private String voucherId;
    
    private String yearPeriod;
}

