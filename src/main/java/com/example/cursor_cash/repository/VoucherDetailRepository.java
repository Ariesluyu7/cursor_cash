package com.example.cursor_cash.repository;

import com.example.cursor_cash.entity.VoucherDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 凭证明细Repository
 */
@Repository
public interface VoucherDetailRepository extends JpaRepository<VoucherDetail, Long> {
    
    /**
     * 根据凭证ID查询明细
     */
    List<VoucherDetail> findByVoucherId(Long voucherId);
    
    /**
     * 根据科目ID查询明细
     */
    List<VoucherDetail> findBySubjectId(Long subjectId);
    
    /**
     * 计算科目借方余额
     */
    @Query("SELECT COALESCE(SUM(vd.debitAmount), 0) FROM VoucherDetail vd WHERE vd.subject.id = :subjectId")
    BigDecimal calculateDebitBalance(@Param("subjectId") Long subjectId);
    
    /**
     * 计算科目贷方余额
     */
    @Query("SELECT COALESCE(SUM(vd.creditAmount), 0) FROM VoucherDetail vd WHERE vd.subject.id = :subjectId")
    BigDecimal calculateCreditBalance(@Param("subjectId") Long subjectId);
    
    /**
     * 根据凭证ID删除明细
     */
    void deleteByVoucherId(Long voucherId);
    
    /**
     * 根据凭证删除明细
     */
    void deleteByVoucher(com.example.cursor_cash.entity.Voucher voucher);
}