package com.example.cursor_cash.csubooks.statement.repository;

import com.example.cursor_cash.csubooks.statement.entity.StatementSubjectBalanceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 科目余额表 Repository
 */
@Repository
public interface StatementSubjectBalanceRepository extends JpaRepository<StatementSubjectBalanceEntity, String> {
    
    /**
     * 根据账套ID、期间和周期类型查询
     */
    List<StatementSubjectBalanceEntity> findByBookIdAndYearPeriodAndPeriodTypeAndDeletedOrderBySubjectCodeAsc(
            String bookId, String yearPeriod, StatementSubjectBalanceEntity.PeriodType periodType, String deleted);
    
    /**
     * 根据账套ID、期间、周期类型和科目ID查询
     */
    Optional<StatementSubjectBalanceEntity> findByBookIdAndYearPeriodAndPeriodTypeAndSubjectIdAndDeleted(
            String bookId, String yearPeriod, StatementSubjectBalanceEntity.PeriodType periodType, 
            String subjectId, String deleted);
    
    /**
     * 根据账套ID查询所有未删除的记录
     */
    List<StatementSubjectBalanceEntity> findByBookIdAndDeletedOrderByYearPeriodDescSubjectCodeAsc(
            String bookId, String deleted);
}



