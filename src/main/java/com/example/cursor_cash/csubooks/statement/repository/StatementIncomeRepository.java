package com.example.cursor_cash.csubooks.statement.repository;

import com.example.cursor_cash.csubooks.statement.entity.StatementIncomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 利润表 Repository
 */
@Repository
public interface StatementIncomeRepository extends JpaRepository<StatementIncomeEntity, String> {
    
    /**
     * 根据账套ID、期间和周期类型查询
     */
    Optional<StatementIncomeEntity> findByBookIdAndYearPeriodAndPeriodTypeAndDeleted(
            String bookId, String yearPeriod, StatementIncomeEntity.PeriodType periodType, String deleted);
    
    /**
     * 根据账套ID查询所有未删除的记录
     */
    List<StatementIncomeEntity> findByBookIdAndDeletedOrderByYearPeriodDesc(
            String bookId, String deleted);
}



