package com.example.cursor_cash.csubooks.sales.repository;

import com.example.cursor_cash.csubooks.sales.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 客户 Repository
 */
@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, String>, JpaSpecificationExecutor<CustomerEntity> {
    
    /**
     * 根据账套ID和编码查询
     */
    Optional<CustomerEntity> findByBookIdAndCodeAndDeleted(String bookId, String code, String deleted);
    
    /**
     * 根据账套ID查询所有启用的客户
     */
    List<CustomerEntity> findByBookIdAndStatusAndDeletedOrderByNameAsc(String bookId, Integer status, String deleted);
}

