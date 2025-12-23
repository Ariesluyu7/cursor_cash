package com.example.cursor_cash.csubooks.journal.repository;

import com.example.cursor_cash.csubooks.journal.entity.JournalSummaryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 收支汇总表 Repository
 */
@Repository
public interface JournalSummaryRepository extends JpaRepository<JournalSummaryEntity, String> {
    
    /**
     * 根据账套ID和账期查询
     */
    List<JournalSummaryEntity> findByBookIdAndYearPeriodAndDeletedOrderBySortIndexAsc(
            String bookId, Integer yearPeriod, String deleted);
    
    /**
     * 根据账套ID、账期和账户类型查询
     */
    List<JournalSummaryEntity> findByBookIdAndYearPeriodAndCategoryAndDeleted(
            String bookId, Integer yearPeriod, String category, String deleted);
    
    /**
     * 根据账套ID分页查询
     */
    Page<JournalSummaryEntity> findByBookIdAndDeleted(String bookId, String deleted, Pageable pageable);
    
    /**
     * 根据账套ID和年度查询
     */
    List<JournalSummaryEntity> findByBookIdAndYearsAndDeletedOrderByYearPeriodAsc(
            String bookId, Integer years, String deleted);
    
    /**
     * 根据ID查询（排除已删除）
     */
    Optional<JournalSummaryEntity> findByIdAndDeleted(String id, String deleted);
    
    /**
     * 检查账期是否已汇总
     */
    @Query("SELECT COUNT(s) > 0 FROM JournalSummaryEntity s WHERE s.bookId = :bookId AND s.yearPeriod = :yearPeriod AND s.deleted = 'n'")
    boolean existsByBookIdAndYearPeriod(@Param("bookId") String bookId, @Param("yearPeriod") Integer yearPeriod);
}



