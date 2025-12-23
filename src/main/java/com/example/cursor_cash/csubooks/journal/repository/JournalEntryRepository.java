package com.example.cursor_cash.csubooks.journal.repository;

import com.example.cursor_cash.csubooks.journal.entity.JournalEntryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 日记账 Repository
 */
@Repository
public interface JournalEntryRepository extends JpaRepository<JournalEntryEntity, String>, JpaSpecificationExecutor<JournalEntryEntity> {
    
    /**
     * 根据账套ID分页查询
     */
    Page<JournalEntryEntity> findByBookIdAndDeletedOrderByTradeDateDesc(String bookId, String deleted, Pageable pageable);
    
    /**
     * 根据账户ID查询
     */
    List<JournalEntryEntity> findByAccIdAndDeletedOrderByTradeDateDesc(String accId, String deleted);
    
    /**
     * 根据账套ID和日期范围查询
     */
    Page<JournalEntryEntity> findByBookIdAndTradeDateBetweenAndDeletedOrderByTradeDateDesc(
            String bookId, LocalDateTime startDate, LocalDateTime endDate, String deleted, Pageable pageable);
    
    /**
     * 根据凭证ID查询
     */
    List<JournalEntryEntity> findByVoucherIdAndDeleted(String voucherId, String deleted);
    
    /**
     * 根据ID查询（排除已删除）
     */
    Optional<JournalEntryEntity> findByIdAndDeleted(String id, String deleted);
    
    /**
     * 根据账户ID和方向查询
     */
    List<JournalEntryEntity> findByAccIdAndDirectionAndDeleted(String accId, String direction, String deleted);
    
    /**
     * 统计账户的交易记录数
     */
    @Query("SELECT COUNT(e) FROM JournalEntryEntity e WHERE e.accId = :accId AND e.deleted = 'n'")
    long countByAccId(@Param("accId") String accId);
}



