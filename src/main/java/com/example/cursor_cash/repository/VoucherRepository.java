package com.example.cursor_cash.repository;

import com.example.cursor_cash.entity.User;
import com.example.cursor_cash.entity.Voucher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 凭证Repository
 */
@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {
    
    /**
     * 根据凭证编号查找凭证
     */
    Optional<Voucher> findByVoucherNo(String voucherNo);
    
    /**
     * 根据凭证状态查找凭证
     */
    List<Voucher> findByStatusOrderByVoucherDateDesc(Voucher.VoucherStatus status);
    
    /**
     * 根据创建人查找凭证
     */
    List<Voucher> findByCreatorOrderByVoucherDateDesc(User creator);
    
    /**
     * 根据审核人查找凭证
     */
    List<Voucher> findByApproverOrderByVoucherDateDesc(User approver);
    
    /**
     * 根据凭证日期范围查找凭证
     */
    List<Voucher> findByVoucherDateBetweenOrderByVoucherDateDesc(LocalDate startDate, LocalDate endDate);
    
    /**
     * 根据凭证日期范围查找凭证（分页）
     */
    Page<Voucher> findByVoucherDateBetweenOrderByVoucherDateDesc(LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    /**
     * 根据摘要模糊查询凭证
     */
    @Query("SELECT v FROM Voucher v WHERE v.summary LIKE %:summary% ORDER BY v.voucherDate DESC")
    List<Voucher> findBySummaryContaining(@Param("summary") String summary);
    
    /**
     * 根据凭证编号模糊查询
     */
    @Query("SELECT v FROM Voucher v WHERE v.voucherNo LIKE %:voucherNo% ORDER BY v.voucherDate DESC")
    List<Voucher> findByVoucherNoContaining(@Param("voucherNo") String voucherNo);
    
    /**
     * 检查凭证编号是否存在
     */
    boolean existsByVoucherNo(String voucherNo);
    
    /**
     * 获取指定日期范围内的凭证数量
     */
    @Query("SELECT COUNT(v) FROM Voucher v WHERE v.voucherDate BETWEEN :startDate AND :endDate")
    Long countByVoucherDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    /**
     * 获取指定状态下的凭证数量
     */
    Long countByStatus(Voucher.VoucherStatus status);
    
    /**
     * 获取待审核凭证数量
     */
    @Query("SELECT COUNT(v) FROM Voucher v WHERE v.status = 'PENDING'")
    Long countPendingVouchers();
    
    /**
     * 获取指定用户创建的凭证数量
     */
    Long countByCreator(User creator);
    
    /**
     * 获取指定用户审核的凭证数量
     */
    Long countByApprover(User approver);
    
    /**
     * 根据多个条件查询凭证（分页）
     */
    @Query("SELECT v FROM Voucher v WHERE " +
           "(:voucherNo IS NULL OR v.voucherNo LIKE %:voucherNo%) AND " +
           "(:startDate IS NULL OR v.voucherDate >= :startDate) AND " +
           "(:endDate IS NULL OR v.voucherDate <= :endDate) AND " +
           "(:status IS NULL OR v.status = :status) AND " +
           "(:summary IS NULL OR v.summary LIKE %:summary%) " +
           "ORDER BY v.voucherDate DESC")
    Page<Voucher> findByConditions(@Param("voucherNo") String voucherNo,
                                   @Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate,
                                   @Param("status") Voucher.VoucherStatus status,
                                   @Param("summary") String summary,
                                   Pageable pageable);
}

