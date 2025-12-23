package com.example.cursor_cash.service;

import com.example.cursor_cash.common.BusinessException;
import com.example.cursor_cash.entity.AccountingSubject;
import com.example.cursor_cash.entity.User;
import com.example.cursor_cash.entity.Voucher;
import com.example.cursor_cash.entity.VoucherDetail;
import com.example.cursor_cash.repository.AccountingSubjectRepository;
import com.example.cursor_cash.repository.VoucherRepository;
import com.example.cursor_cash.repository.VoucherDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * 凭证服务类
 */
@Service
@RequiredArgsConstructor
@Transactional
public class VoucherService {
    
    private final VoucherRepository voucherRepository;
    private final VoucherDetailRepository voucherDetailRepository;
    private final AccountingSubjectRepository accountingSubjectRepository;
    
    /**
     * 创建凭证
     */
    public Voucher createVoucher(Voucher voucher, List<VoucherDetail> details) {
        // 检查凭证编号是否已存在
        if (voucherRepository.existsByVoucherNo(voucher.getVoucherNo())) {
            throw new BusinessException(400, "凭证编号已存在");
        }
        
        // 验证借贷平衡
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        
        for (VoucherDetail detail : details) {
            if (detail.getDebitAmount().compareTo(BigDecimal.ZERO) > 0) {
                totalDebit = totalDebit.add(detail.getDebitAmount());
            }
            if (detail.getCreditAmount().compareTo(BigDecimal.ZERO) > 0) {
                totalCredit = totalCredit.add(detail.getCreditAmount());
            }
        }
        
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new BusinessException(400, "借贷不平衡，借方总额：" + totalDebit + "，贷方总额：" + totalCredit);
        }
        
        // 设置凭证总额
        voucher.setTotalDebit(totalDebit);
        voucher.setTotalCredit(totalCredit);
        
        // 保存凭证
        Voucher savedVoucher = voucherRepository.save(voucher);
        
        // 保存凭证明细
        for (VoucherDetail detail : details) {
            // 查找会计科目
            AccountingSubject subject = accountingSubjectRepository.findById(detail.getSubject().getId())
                    .orElseThrow(() -> new BusinessException(404, "会计科目不存在"));
            detail.setSubject(subject);
            detail.setVoucher(savedVoucher);
            voucherDetailRepository.save(detail);
        }
        
        return savedVoucher;
    }
    
    /**
     * 更新凭证
     */
    public Voucher updateVoucher(Voucher voucher, List<VoucherDetail> details) {
        Voucher existingVoucher = voucherRepository.findById(voucher.getId())
                .orElseThrow(() -> new BusinessException(404, "凭证不存在"));
        
        // 检查凭证状态
        if (existingVoucher.getStatus() != Voucher.VoucherStatus.PENDING) {
            throw new BusinessException(400, "只能修改待审核状态的凭证");
        }
        
        // 检查凭证编号是否被其他凭证使用
        if (!existingVoucher.getVoucherNo().equals(voucher.getVoucherNo()) && 
            voucherRepository.existsByVoucherNo(voucher.getVoucherNo())) {
            throw new BusinessException(400, "凭证编号已存在");
        }
        
        // 验证借贷平衡
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        
        for (VoucherDetail detail : details) {
            if (detail.getDebitAmount().compareTo(BigDecimal.ZERO) > 0) {
                totalDebit = totalDebit.add(detail.getDebitAmount());
            }
            if (detail.getCreditAmount().compareTo(BigDecimal.ZERO) > 0) {
                totalCredit = totalCredit.add(detail.getCreditAmount());
            }
        }
        
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new BusinessException(400, "借贷不平衡，借方总额：" + totalDebit + "，贷方总额：" + totalCredit);
        }
        
        // 更新凭证信息
        existingVoucher.setVoucherNo(voucher.getVoucherNo());
        existingVoucher.setVoucherDate(voucher.getVoucherDate());
        existingVoucher.setSummary(voucher.getSummary());
        existingVoucher.setTotalDebit(totalDebit);
        existingVoucher.setTotalCredit(totalCredit);
        existingVoucher.setAttachmentUrl(voucher.getAttachmentUrl());
        
        // 保存凭证
        Voucher savedVoucher = voucherRepository.save(existingVoucher);
        
        // 删除原有明细
        voucherDetailRepository.deleteByVoucher(savedVoucher);
        
        // 保存新明细
        for (VoucherDetail detail : details) {
            detail.setVoucher(savedVoucher);
            voucherDetailRepository.save(detail);
        }
        
        return savedVoucher;
    }
    
    /**
     * 审核凭证
     */
    public Voucher approveVoucher(Long voucherId, User approver) {
        Voucher voucher = voucherRepository.findById(voucherId)
                .orElseThrow(() -> new BusinessException(404, "凭证不存在"));
        
        if (voucher.getStatus() != Voucher.VoucherStatus.PENDING) {
            throw new BusinessException(400, "只能审核待审核状态的凭证");
        }
        
        voucher.setStatus(Voucher.VoucherStatus.APPROVED);
        voucher.setApprover(approver);
        voucher.setApprovedAt(java.time.LocalDateTime.now());
        
        return voucherRepository.save(voucher);
    }
    
    /**
     * 反审核凭证
     */
    public Voucher unapproveVoucher(Long voucherId) {
        Voucher voucher = voucherRepository.findById(voucherId)
                .orElseThrow(() -> new BusinessException(404, "凭证不存在"));
        
        if (voucher.getStatus() != Voucher.VoucherStatus.APPROVED) {
            throw new BusinessException(400, "只能反审核已审核状态的凭证");
        }
        
        voucher.setStatus(Voucher.VoucherStatus.PENDING);
        voucher.setApprover(null);
        voucher.setApprovedAt(null);
        
        return voucherRepository.save(voucher);
    }
    
    /**
     * 结转凭证
     */
    public Voucher closeVoucher(Long voucherId) {
        Voucher voucher = voucherRepository.findById(voucherId)
                .orElseThrow(() -> new BusinessException(404, "凭证不存在"));
        
        if (voucher.getStatus() != Voucher.VoucherStatus.APPROVED) {
            throw new BusinessException(400, "只能结转已审核状态的凭证");
        }
        
        voucher.setStatus(Voucher.VoucherStatus.CLOSED);
        
        return voucherRepository.save(voucher);
    }
    
    /**
     * 根据ID查找凭证
     */
    @Transactional(readOnly = true)
    public Optional<Voucher> findById(Long id) {
        return voucherRepository.findById(id);
    }
    
    /**
     * 根据凭证编号查找凭证
     */
    @Transactional(readOnly = true)
    public Optional<Voucher> findByVoucherNo(String voucherNo) {
        return voucherRepository.findByVoucherNo(voucherNo);
    }
    
    /**
     * 根据凭证状态查找凭证
     */
    @Transactional(readOnly = true)
    public List<Voucher> findByStatus(Voucher.VoucherStatus status) {
        return voucherRepository.findByStatusOrderByVoucherDateDesc(status);
    }
    
    /**
     * 根据创建人查找凭证
     */
    @Transactional(readOnly = true)
    public List<Voucher> findByCreator(User creator) {
        return voucherRepository.findByCreatorOrderByVoucherDateDesc(creator);
    }
    
    /**
     * 根据审核人查找凭证
     */
    @Transactional(readOnly = true)
    public List<Voucher> findByApprover(User approver) {
        return voucherRepository.findByApproverOrderByVoucherDateDesc(approver);
    }
    
    /**
     * 根据凭证日期范围查找凭证
     */
    @Transactional(readOnly = true)
    public List<Voucher> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return voucherRepository.findByVoucherDateBetweenOrderByVoucherDateDesc(startDate, endDate);
    }
    
    /**
     * 根据凭证日期范围查找凭证（分页）
     */
    @Transactional(readOnly = true)
    public Page<Voucher> findByDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return voucherRepository.findByVoucherDateBetweenOrderByVoucherDateDesc(startDate, endDate, pageable);
    }
    
    /**
     * 根据多个条件查询凭证（分页）
     */
    @Transactional(readOnly = true)
    public Page<Voucher> findByConditions(String voucherNo, LocalDate startDate, LocalDate endDate, 
                                        Voucher.VoucherStatus status, String summary, Pageable pageable) {
        return voucherRepository.findByConditions(voucherNo, startDate, endDate, status, summary, pageable);
    }
    
    /**
     * 根据摘要模糊查询凭证
     */
    @Transactional(readOnly = true)
    public List<Voucher> searchBySummary(String summary) {
        return voucherRepository.findBySummaryContaining(summary);
    }
    
    /**
     * 根据凭证编号模糊查询
     */
    @Transactional(readOnly = true)
    public List<Voucher> searchByVoucherNo(String voucherNo) {
        return voucherRepository.findByVoucherNoContaining(voucherNo);
    }
    
    /**
     * 获取所有凭证
     */
    @Transactional(readOnly = true)
    public List<Voucher> findAll() {
        return voucherRepository.findAll();
    }
    
    /**
     * 删除凭证
     */
    public void deleteVoucher(Long id) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "凭证不存在"));
        
        // 检查凭证状态
        if (voucher.getStatus() != Voucher.VoucherStatus.PENDING) {
            throw new BusinessException(400, "只能删除待审核状态的凭证");
        }
        
        voucherRepository.delete(voucher);
    }
    
    /**
     * 生成凭证编号
     */
    public String generateVoucherNo() {
        LocalDate today = LocalDate.now();
        String dateStr = today.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 获取当日凭证数量
        Long count = voucherRepository.countByVoucherDateBetween(
            today.atStartOfDay().toLocalDate(), 
            today.plusDays(1).atStartOfDay().toLocalDate().minusDays(1)
        );
        
        return String.format("V%s%04d", dateStr, count + 1);
    }
    
    /**
     * 获取待审核凭证数量
     */
    @Transactional(readOnly = true)
    public Long getPendingVoucherCount() {
        return voucherRepository.countPendingVouchers();
    }
    
    /**
     * 获取指定用户创建的凭证数量
     */
    @Transactional(readOnly = true)
    public Long getVoucherCountByCreator(User creator) {
        return voucherRepository.countByCreator(creator);
    }
    
    /**
     * 获取指定用户审核的凭证数量
     */
    @Transactional(readOnly = true)
    public Long getVoucherCountByApprover(User approver) {
        return voucherRepository.countByApprover(approver);
    }
}

