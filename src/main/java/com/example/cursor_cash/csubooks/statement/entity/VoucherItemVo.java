package com.example.cursor_cash.csubooks.statement.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 凭证明细VO（用于明细账查询）
 * 对应表：voucher_item
 */
@Data
public class VoucherItemVo {
    
    private String id;
    
    private String bookId;
    
    private String voucherId;
    
    private LocalDate voucherDate;
    
    private String summary;
    
    private String subjectId;
    
    private String subjectCode;
    
    private String subjectName;
    
    private BigDecimal debitAmount;
    
    private BigDecimal creditAmount;
    
    private Integer num;
    
    private BigDecimal price;
    
    private BigDecimal cumulativeDebit;
    
    private BigDecimal cumulativeCredit;
    
    private BigDecimal subjectBalance;
    
    private Integer carryForward;
    
    // 凭证相关信息
    private String voucherWord;
    
    private String voucherWordHead;
    
    private Integer voucherWordNum;
    
    private String voucherStatus;
}

