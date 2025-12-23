package com.example.cursor_cash.csubooks.purchase.repository;

import com.example.cursor_cash.csubooks.purchase.entity.SupplierEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 供应商 Repository
 */
@Repository
public interface SupplierRepository extends JpaRepository<SupplierEntity, String>, JpaSpecificationExecutor<SupplierEntity> {
    
    /**
     * 根据账套ID和编码查询
     */
    Optional<SupplierEntity> findByBookIdAndCodeAndDeleted(String bookId, String code, String deleted);
    
    /**
     * 根据账套ID查询所有启用的供应商
     */
    List<SupplierEntity> findByBookIdAndStatusAndDeletedOrderByNameAsc(String bookId, Integer status, String deleted);
}

