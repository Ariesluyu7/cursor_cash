package com.example.cursor_cash.csubooks.voucher.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 凭证明细辅助核算关联
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "voucher_auxiliary")
public class VoucherAuxiliaryEntity {

    @Id
    @Column(length = 45)
    private String id;

    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;

    @Column(name = "voucher_id", length = 45, nullable = false)
    private String voucherId;

    @Column(name = "voucher_item_id", length = 45, nullable = false)
    private String voucherItemId;

    @Column(name = "auxiliary", length = 2, nullable = false)
    private String auxiliary;

    @Column(name = "auxiliary_name", length = 32, nullable = false)
    private String auxiliaryName;

    @Column(name = "item_id", length = 45, nullable = false)
    private String itemId;

    @Column(name = "item_name", length = 64, nullable = false)
    private String itemName;
}



