package com.example.cursor_cash.controller;

import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.entity.AccountingSubject;
import com.example.cursor_cash.entity.User;
import com.example.cursor_cash.entity.Voucher;
import com.example.cursor_cash.entity.VoucherDetail;
import com.example.cursor_cash.service.VoucherService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 凭证管理控制器
 */
@RestController
@RequestMapping("/api/vouchers")
@RequiredArgsConstructor
public class VoucherController {
    
    private final VoucherService voucherService;
    
    /**
     * 创建凭证
     */
    @PostMapping
    public Result<Voucher> createVoucher(@Valid @RequestBody VoucherRequest request, Authentication authentication) {
        User creator = (User) authentication.getPrincipal();
        
        // 创建凭证对象
        Voucher voucher = new Voucher();
        voucher.setVoucherNo(request.getVoucherNo());
        voucher.setVoucherDate(request.getVoucherDate());
        voucher.setSummary(request.getSummary());
        voucher.setCreator(creator);
        voucher.setStatus(Voucher.VoucherStatus.PENDING);
        
        // 创建凭证明细
        List<VoucherDetail> details = new ArrayList<>();
        for (VoucherDetailRequest detailRequest : request.getDetails()) {
            VoucherDetail detail = new VoucherDetail();
            detail.setSubject(new AccountingSubject());
            detail.getSubject().setId(detailRequest.getAccountingSubjectId());
            detail.setDebitAmount(detailRequest.getDebitAmount());
            detail.setCreditAmount(detailRequest.getCreditAmount());
            detail.setSummary(detailRequest.getSummary());
            details.add(detail);
        }
        
        Voucher createdVoucher = voucherService.createVoucher(voucher, details);
        return Result.success("凭证创建成功", createdVoucher);
    }
    
    /**
     * 更新凭证
     */
    @PutMapping("/{id}")
    public Result<Voucher> updateVoucher(@PathVariable Long id, @Valid @RequestBody VoucherRequest request, Authentication authentication) {
        User creator = (User) authentication.getPrincipal();
        
        // 创建凭证对象
        Voucher voucher = new Voucher();
        voucher.setId(id);
        voucher.setVoucherNo(request.getVoucherNo());
        voucher.setVoucherDate(request.getVoucherDate());
        voucher.setSummary(request.getSummary());
        voucher.setCreator(creator);
        voucher.setStatus(Voucher.VoucherStatus.PENDING);
        
        // 创建凭证明细
        List<VoucherDetail> details = new ArrayList<>();
        for (VoucherDetailRequest detailRequest : request.getDetails()) {
            VoucherDetail detail = new VoucherDetail();
            detail.setSubject(new AccountingSubject());
            detail.getSubject().setId(detailRequest.getAccountingSubjectId());
            detail.setDebitAmount(detailRequest.getDebitAmount());
            detail.setCreditAmount(detailRequest.getCreditAmount());
            detail.setSummary(detailRequest.getSummary());
            details.add(detail);
        }
        
        Voucher updatedVoucher = voucherService.updateVoucher(voucher, details);
        return Result.success("凭证更新成功", updatedVoucher);
    }
    
    /**
     * 审核凭证
     */
    @PutMapping("/{id}/approve")
    public Result<Voucher> approveVoucher(@PathVariable Long id, Authentication authentication) {
        User approver = (User) authentication.getPrincipal();
        Voucher voucher = voucherService.approveVoucher(id, approver);
        return Result.success("凭证审核成功", voucher);
    }
    
    /**
     * 反审核凭证
     */
    @PutMapping("/{id}/unapprove")
    public Result<Voucher> unapproveVoucher(@PathVariable Long id) {
        Voucher voucher = voucherService.unapproveVoucher(id);
        return Result.success("凭证反审核成功", voucher);
    }
    
    /**
     * 结转凭证
     */
    @PutMapping("/{id}/close")
    public Result<Voucher> closeVoucher(@PathVariable Long id) {
        Voucher voucher = voucherService.closeVoucher(id);
        return Result.success("凭证结转成功", voucher);
    }
    
    /**
     * 根据ID获取凭证
     */
    @GetMapping("/{id}")
    public Result<Voucher> getVoucherById(@PathVariable Long id) {
        Optional<Voucher> voucher = voucherService.findById(id);
        if (voucher.isPresent()) {
            return Result.success(voucher.get());
        } else {
            return Result.notFound("凭证不存在");
        }
    }
    
    /**
     * 根据凭证编号获取凭证
     */
    @GetMapping("/no/{voucherNo}")
    public Result<Voucher> getVoucherByNo(@PathVariable String voucherNo) {
        Optional<Voucher> voucher = voucherService.findByVoucherNo(voucherNo);
        if (voucher.isPresent()) {
            return Result.success(voucher.get());
        } else {
            return Result.notFound("凭证不存在");
        }
    }
    
    /**
     * 根据凭证状态获取凭证
     */
    @GetMapping("/status/{status}")
    public Result<List<Voucher>> getVouchersByStatus(@PathVariable Voucher.VoucherStatus status) {
        List<Voucher> vouchers = voucherService.findByStatus(status);
        return Result.success(vouchers);
    }
    
    /**
     * 根据凭证日期范围获取凭证
     */
    @GetMapping("/date-range")
    public Result<List<Voucher>> getVouchersByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<Voucher> vouchers = voucherService.findByDateRange(startDate, endDate);
        return Result.success(vouchers);
    }
    
    /**
     * 根据凭证日期范围获取凭证（分页）
     */
    @GetMapping("/date-range/page")
    public Result<Page<Voucher>> getVouchersByDateRangePage(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "voucherDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Voucher> vouchers = voucherService.findByDateRange(startDate, endDate, pageable);
        return Result.success(vouchers);
    }
    
    /**
     * 根据多个条件查询凭证（分页）
     */
    @GetMapping("/search")
    public Result<Page<Voucher>> searchVouchers(
            @RequestParam(required = false) String voucherNo,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) Voucher.VoucherStatus status,
            @RequestParam(required = false) String summary,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "voucherDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Voucher> vouchers = voucherService.findByConditions(voucherNo, startDate, endDate, status, summary, pageable);
        return Result.success(vouchers);
    }
    
    /**
     * 根据摘要搜索凭证
     */
    @GetMapping("/search/summary")
    public Result<List<Voucher>> searchVouchersBySummary(@RequestParam String summary) {
        List<Voucher> vouchers = voucherService.searchBySummary(summary);
        return Result.success(vouchers);
    }
    
    /**
     * 根据凭证编号搜索凭证
     */
    @GetMapping("/search/voucher-no")
    public Result<List<Voucher>> searchVouchersByVoucherNo(@RequestParam String voucherNo) {
        List<Voucher> vouchers = voucherService.searchByVoucherNo(voucherNo);
        return Result.success(vouchers);
    }
    
    /**
     * 获取所有凭证
     */
    @GetMapping
    public Result<List<Voucher>> getAllVouchers() {
        List<Voucher> vouchers = voucherService.findAll();
        return Result.success(vouchers);
    }
    
    /**
     * 删除凭证
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteVoucher(@PathVariable Long id) {
        voucherService.deleteVoucher(id);
        return Result.success("凭证删除成功");
    }
    
    /**
     * 生成凭证编号
     */
    @GetMapping("/generate-voucher-no")
    public Result<Map<String, String>> generateVoucherNo() {
        String voucherNo = voucherService.generateVoucherNo();
        Map<String, String> data = new HashMap<>();
        data.put("voucherNo", voucherNo);
        return Result.success(data);
    }
    
    /**
     * 获取凭证统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getVoucherStatistics(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        
        Long pendingCount = voucherService.getPendingVoucherCount();
        Long createdCount = voucherService.getVoucherCountByCreator(user);
        Long approvedCount = voucherService.getVoucherCountByApprover(user);
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("pending", pendingCount);
        statistics.put("created", createdCount);
        statistics.put("approved", approvedCount);
        
        return Result.success(statistics);
    }
    
    /**
     * 凭证请求类
     */
    public static class VoucherRequest {
        private String voucherNo;
        private LocalDate voucherDate;
        private String summary;
        private List<VoucherDetailRequest> details;
        
        public String getVoucherNo() {
            return voucherNo;
        }
        
        public void setVoucherNo(String voucherNo) {
            this.voucherNo = voucherNo;
        }
        
        public LocalDate getVoucherDate() {
            return voucherDate;
        }
        
        public void setVoucherDate(LocalDate voucherDate) {
            this.voucherDate = voucherDate;
        }
        
        public String getSummary() {
            return summary;
        }
        
        public void setSummary(String summary) {
            this.summary = summary;
        }
        
        public List<VoucherDetailRequest> getDetails() {
            return details;
        }
        
        public void setDetails(List<VoucherDetailRequest> details) {
            this.details = details;
        }
    }
    
    /**
     * 凭证明细请求类
     */
    public static class VoucherDetailRequest {
        private Long accountingSubjectId;
        private BigDecimal debitAmount;
        private BigDecimal creditAmount;
        private String summary;
        
        public Long getAccountingSubjectId() {
            return accountingSubjectId;
        }
        
        public void setAccountingSubjectId(Long accountingSubjectId) {
            this.accountingSubjectId = accountingSubjectId;
        }
        
        public BigDecimal getDebitAmount() {
            return debitAmount;
        }
        
        public void setDebitAmount(BigDecimal debitAmount) {
            this.debitAmount = debitAmount;
        }
        
        public BigDecimal getCreditAmount() {
            return creditAmount;
        }
        
        public void setCreditAmount(BigDecimal creditAmount) {
            this.creditAmount = creditAmount;
        }
        
        public String getSummary() {
            return summary;
        }
        
        public void setSummary(String summary) {
            this.summary = summary;
        }
    }
}
