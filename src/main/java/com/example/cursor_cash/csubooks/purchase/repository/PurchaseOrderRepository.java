package com.example.cursor_cash.csubooks.purchase.repository;

import com.example.cursor_cash.csubooks.purchase.entity.PurchaseOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 采购订单 Repository
 */
@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrderEntity, String>, JpaSpecificationExecutor<PurchaseOrderEntity> {
    
    /**
     * 根据订单编号查询
     */
    Optional<PurchaseOrderEntity> findByOrderNoAndDeleted(String orderNo, String deleted);
}

