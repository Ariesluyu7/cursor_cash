package com.example.cursor_cash.csubooks.settlement.repository;

import com.example.cursor_cash.csubooks.settlement.entity.SettlementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 结账记录 Repository
 */
@Repository
public interface SettlementRepository extends JpaRepository<SettlementEntity, String>, JpaSpecificationExecutor<SettlementEntity> {
    
    /**
     * 根据账套ID和账期查询
     */
    Optional<SettlementEntity> findByBookIdAndYearPeriodAndDeleted(
            String bookId, String yearPeriod, String deleted);
    
    /**
     * 根据账套ID和年份查询
     */
    List<SettlementEntity> findByBookIdAndYearAndDeletedOrderByYearPeriodDesc(
            String bookId, Integer year, String deleted);
    
    /**
     * 根据账套ID查询所有未删除的记录
     */
    List<SettlementEntity> findByBookIdAndDeletedOrderByYearPeriodDesc(
            String bookId, String deleted);
    
    /**
     * 根据账套ID查询当前账期
     */
    Optional<SettlementEntity> findFirstByBookIdAndDeletedOrderByYearPeriodDesc(
            String bookId, String deleted);
}

