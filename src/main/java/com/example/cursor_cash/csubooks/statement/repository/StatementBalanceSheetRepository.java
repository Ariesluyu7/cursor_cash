package com.example.cursor_cash.csubooks.statement.repository;

import com.example.cursor_cash.csubooks.statement.entity.StatementBalanceSheetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 资产负债表 Repository
 */
@Repository
public interface StatementBalanceSheetRepository extends JpaRepository<StatementBalanceSheetEntity, String> {
    
    /**
     * 根据账套ID、期间和周期类型查询
     */
    Optional<StatementBalanceSheetEntity> findByBookIdAndYearPeriodAndPeriodTypeAndDeleted(
            String bookId, String yearPeriod, StatementBalanceSheetEntity.PeriodType periodType, String deleted);
    
    /**
     * 根据账套ID查询所有未删除的记录
     */
    List<StatementBalanceSheetEntity> findByBookIdAndDeletedOrderByYearPeriodDesc(
            String bookId, String deleted);
}



