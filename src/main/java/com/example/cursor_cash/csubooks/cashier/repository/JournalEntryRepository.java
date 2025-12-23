package com.example.cursor_cash.csubooks.cashier.repository;

import com.example.cursor_cash.csubooks.cashier.entity.JournalEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 日记账分录 Repository
 */
@Repository
public interface JournalEntryRepository extends JpaRepository<JournalEntryEntity, String>, JpaSpecificationExecutor<JournalEntryEntity> {
    
    /**
     * 根据账套ID和账户ID查询
     */
    List<JournalEntryEntity> findByBookIdAndAccIdAndDeletedOrderByTradeDateDesc(
            String bookId, String accId, String deleted);
    
    /**
     * 根据账套ID和账户类型查询
     */
    List<JournalEntryEntity> findByBookIdAndCategoryAndDeletedOrderByTradeDateDesc(
            String bookId, JournalEntryEntity.AccountCategory category, String deleted);
    
    /**
     * 根据凭证ID查询
     */
    List<JournalEntryEntity> findByVoucherIdAndDeleted(String voucherId, String deleted);
    
    /**
     * 根据账套ID和时间范围查询
     */
    List<JournalEntryEntity> findByBookIdAndTradeDateBetweenAndDeletedOrderByTradeDateDesc(
            String bookId, LocalDateTime start, LocalDateTime end, String deleted);
}

