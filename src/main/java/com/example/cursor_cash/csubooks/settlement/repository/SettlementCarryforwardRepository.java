package com.example.cursor_cash.csubooks.settlement.repository;

import com.example.cursor_cash.csubooks.settlement.entity.SettlementCarryforwardEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 期末结转记录 Repository
 */
@Repository
public interface SettlementCarryforwardRepository extends JpaRepository<SettlementCarryforwardEntity, String>, JpaSpecificationExecutor<SettlementCarryforwardEntity> {
    
    /**
     * 根据账套ID和账期查询
     */
    List<SettlementCarryforwardEntity> findByBookIdAndYearPeriodAndDeleted(
            String bookId, String yearPeriod, String deleted);
    
    /**
     * 根据账套ID和凭证模板ID查询
     */
    List<SettlementCarryforwardEntity> findByBookIdAndVoucherTemplateIdAndDeleted(
            String bookId, String voucherTemplateId, String deleted);
    
    /**
     * 根据凭证ID查询
     */
    Optional<SettlementCarryforwardEntity> findByVoucherIdAndDeleted(String voucherId, String deleted);
    
    /**
     * 根据账套ID查询所有未删除的记录
     */
    List<SettlementCarryforwardEntity> findByBookIdAndDeletedOrderByYearPeriodDesc(
            String bookId, String deleted);
}

