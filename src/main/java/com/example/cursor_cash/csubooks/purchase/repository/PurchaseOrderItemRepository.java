package com.example.cursor_cash.csubooks.purchase.repository;

import com.example.cursor_cash.csubooks.purchase.entity.PurchaseOrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 采购订单明细 Repository
 */
@Repository
public interface PurchaseOrderItemRepository extends JpaRepository<PurchaseOrderItemEntity, String> {
    
    /**
     * 根据订单ID查询明细
     */
    List<PurchaseOrderItemEntity> findByOrderIdAndDeletedOrderByItemNoAsc(String orderId, String deleted);
    
    /**
     * 根据订单ID删除明细
     */
    void deleteByOrderId(String orderId);
}

