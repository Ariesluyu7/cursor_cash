package com.example.cursor_cash.csubooks.voucher.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * 凭证项现金流量关系
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "voucher_item_cash_flow")
public class VoucherItemCashFlowEntity {

    @Id
    @Column(length = 45)
    private String id;

    @Column(name = "voucher_item_id", length = 45, nullable = false)
    private String voucherItemId;

    @Column(name = "cash_flow_item_code", length = 128)
    private String cashFlowItemCode;

    @Column(name = "cash_flow_balance", precision = 18, scale = 2)
    private BigDecimal cashFlowBalance = BigDecimal.ZERO;

    @Column(name = "cash_flow_item_type", nullable = false)
    private Integer cashFlowItemType = 0;

    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;

    @Column(name = "created_by", length = 45)
    private String createdBy;

    @Column(name = "created_date")
    private java.time.LocalDateTime createdDate;

    @Column(name = "modified_by", length = 45)
    private String modifiedBy;

    @Column(name = "modified_date")
    private java.time.LocalDateTime modifiedDate;
}



