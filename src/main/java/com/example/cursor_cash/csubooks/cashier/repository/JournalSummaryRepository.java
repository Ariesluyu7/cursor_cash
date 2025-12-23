package com.example.cursor_cash.csubooks.cashier.repository;

import com.example.cursor_cash.csubooks.cashier.entity.JournalSummaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 日记账汇总 Repository
 */
@Repository
public interface JournalSummaryRepository extends JpaRepository<JournalSummaryEntity, String>, JpaSpecificationExecutor<JournalSummaryEntity> {
    
    /**
     * 根据账套ID和年度期间查询
     */
    List<JournalSummaryEntity> findByBookIdAndYearPeriodAndDeletedOrderByAccCodeAsc(
            String bookId, Integer yearPeriod, String deleted);
    
    /**
     * 根据账套ID、年度期间和账户编码查询
     */
    Optional<JournalSummaryEntity> findByBookIdAndYearPeriodAndAccCodeAndDeleted(
            String bookId, Integer yearPeriod, String accCode, String deleted);
    
    /**
     * 根据账套ID查询所有未删除的记录
     */
    List<JournalSummaryEntity> findByBookIdAndDeletedOrderByYearPeriodDescAccCodeAsc(
            String bookId, String deleted);
}

