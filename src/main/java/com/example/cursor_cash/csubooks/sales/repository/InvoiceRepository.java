package com.example.cursor_cash.csubooks.sales.repository;

import com.example.cursor_cash.csubooks.sales.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 发票 Repository
 */
@Repository
public interface InvoiceRepository extends JpaRepository<InvoiceEntity, String>, JpaSpecificationExecutor<InvoiceEntity> {
    
    /**
     * 根据发票编号查询
     */
    Optional<InvoiceEntity> findByInvoiceNoAndDeleted(String invoiceNo, String deleted);
}

