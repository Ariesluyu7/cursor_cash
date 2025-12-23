package com.example.cursor_cash.csubooks.sales.repository;

import com.example.cursor_cash.csubooks.sales.entity.InvoiceItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 发票明细 Repository
 */
@Repository
public interface InvoiceItemRepository extends JpaRepository<InvoiceItemEntity, String> {
    
    /**
     * 根据发票ID查询明细
     */
    List<InvoiceItemEntity> findByInvoiceIdAndDeletedOrderByItemNoAsc(String invoiceId, String deleted);
    
    /**
     * 根据发票ID删除明细
     */
    void deleteByInvoiceId(String invoiceId);
}

