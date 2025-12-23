package com.example.cursor_cash.csubooks.statement.repository;

import com.example.cursor_cash.csubooks.statement.entity.StatementCashFlowEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 现金流量表 Repository
 */
@Repository
public interface StatementCashFlowRepository extends JpaRepository<StatementCashFlowEntity, String> {
    
    /**
     * 根据账套ID和报表日期查询
     */
    List<StatementCashFlowEntity> findByBookIdAndReportDateAndDeletedOrderBySortIndexAsc(
            String bookId, LocalDate reportDate, String deleted);
    
    /**
     * 根据账套ID、报表日期和周期类型查询
     */
    List<StatementCashFlowEntity> findByBookIdAndReportDateAndPeriodTypeAndDeletedOrderBySortIndexAsc(
            String bookId, LocalDate reportDate, StatementCashFlowEntity.PeriodType periodType, String deleted);
    
    /**
     * 根据账套ID和报表日期范围查询
     */
    @Query("SELECT s FROM StatementCashFlowEntity s WHERE s.bookId = :bookId " +
           "AND s.reportDate BETWEEN :startDate AND :endDate AND s.deleted = 'n' " +
           "ORDER BY s.reportDate DESC, s.sortIndex ASC")
    List<StatementCashFlowEntity> findByBookIdAndReportDateBetween(
            @Param("bookId") String bookId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}



