package com.example.cursor_cash.csubooks.voucher.repository;

import com.example.cursor_cash.csubooks.voucher.entity.VoucherEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VoucherRepository extends JpaRepository<VoucherEntity, String>, JpaSpecificationExecutor<VoucherEntity> {
}

