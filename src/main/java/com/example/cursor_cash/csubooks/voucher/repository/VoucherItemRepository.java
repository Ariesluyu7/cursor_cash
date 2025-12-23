package com.example.cursor_cash.csubooks.voucher.repository;

import com.example.cursor_cash.csubooks.voucher.entity.VoucherItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface VoucherItemRepository extends JpaRepository<VoucherItemEntity, String>, JpaSpecificationExecutor<VoucherItemEntity> {
    List<VoucherItemEntity> findByVoucherId(String voucherId);
    void deleteByVoucherId(String voucherId);
}

