package com.example.cursor_cash.csubooks.voucher.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 凭证明细
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "voucher_item")
public class VoucherItemEntity {

    @Id
    @Column(length = 45)
    private String id;

    /** 所属账套 */
    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;

    /** 凭证ID */
    @Column(name = "voucher_id", length = 45, nullable = false)
    private String voucherId;

    /** 业务日期 */
    @Column(name = "voucher_date")
    private LocalDate voucherDate;

    /** 摘要 */
    @Column(length = 64, nullable = false)
    private String summary;

    /** 会计科目 */
    @Column(name = "subject_id", length = 45, nullable = false)
    private String subjectId;

    @Column(name = "subject_name", length = 256, nullable = false)
    private String subjectName;

    @Column(name = "subject_code", length = 56, nullable = false)
    private String subjectCode;

    /** 借方金额 */
    @Column(name = "debit_amount", precision = 18, scale = 2)
    private BigDecimal debitAmount;

    /** 贷方金额 */
    @Column(name = "credit_amount", precision = 18, scale = 2)
    private BigDecimal creditAmount;

    /** 数量/单价等 */
    @Column(name = "num")
    private Integer num;

    @Column(name = "price", precision = 18, scale = 2)
    private BigDecimal price;

    @Column(name = "cumulative_debit", precision = 18, scale = 2)
    private BigDecimal cumulativeDebit;

    @Column(name = "cumulative_credit", precision = 18, scale = 2)
    private BigDecimal cumulativeCredit;

    /** 科目余额 */
    @Column(name = "subject_balance", precision = 18, scale = 2, nullable = false)
    private BigDecimal subjectBalance = BigDecimal.ZERO;

    /** 结转损益标识 */
    @Column(name = "carry_forward")
    private Boolean carryForward = false;

    /** 逻辑删除标记 */
    @Column(length = 1, nullable = false)
    private String deleted = "n";
}



