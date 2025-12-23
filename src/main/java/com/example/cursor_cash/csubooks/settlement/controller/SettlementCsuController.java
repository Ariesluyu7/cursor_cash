package com.example.cursor_cash.csubooks.settlement.controller;

import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.csubooks.settlement.dto.*;
import com.example.cursor_cash.csubooks.settlement.entity.SettlementEntity;
import com.example.cursor_cash.csubooks.settlement.service.SettlementCsuService;
import com.example.cursor_cash.csubooks.settlement.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CSUBooks 结账模块接口
 */
@RestController
@RequestMapping("/settlement")
@RequiredArgsConstructor
@Slf4j
public class SettlementCsuController {
    
    private final SettlementCsuService settlementService;
    
    // ==================== 账期列表 ====================
    
    /**
     * 分页查询账期列表
     */
    @GetMapping("/fetch")
    public Result<Page<SettlementEntity>> getSettlementPage(
            @RequestParam String bookId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        SettlementPageDto dto = new SettlementPageDto();
        dto.setBookId(bookId);
        dto.setYear(year);
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        return Result.success(settlementService.getSettlementPage(dto));
    }
    
    /**
     * 获取当前账期
     */
    @GetMapping("/current")
    public Result<SettlementEntity> getCurrentTerm(@RequestParam String bookId) {
        return Result.success(settlementService.getCurrentTerm(bookId));
    }
    
    /**
     * 检查账期是否已结账
     */
    @GetMapping("/check")
    public Result<Boolean> checkPeriod(
            @RequestParam String bookId,
            @RequestParam String yearPeriod) {
        return Result.success(settlementService.checkPeriod(bookId, yearPeriod));
    }
    
    // ==================== 结账 ====================
    
    /**
     * 结账
     */
    @GetMapping("/checkout")
    public Result<SettlementEntity> checkout(
            @RequestParam String bookId,
            @RequestParam String yearPeriod,
            @RequestParam(required = false) java.math.BigDecimal endingBalance) {
        SettlementDto dto = new SettlementDto();
        dto.setBookId(bookId);
        dto.setYearPeriod(yearPeriod);
        dto.setEndingBalance(endingBalance);
        return Result.success(settlementService.checkout(dto));
    }
    
    /**
     * 结账验证
     */
    @GetMapping("/verify")
    public Result<List<SettlementVerifyVo>> verify(@RequestParam String bookId) {
        return Result.success(settlementService.verify(bookId));
    }
    
    // ==================== 期末处理 ====================
    
    /**
     * 查询期末结转列表
     */
    @GetMapping("/carryforward/fetch")
    public Result<Page<SettlementCarryforwardVo>> getCarryforwardPage(
            @RequestParam String bookId,
            @RequestParam(required = false) String yearPeriod,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        return Result.success(settlementService.getCarryforwardPage(bookId, yearPeriod, pageNum, pageSize));
    }
    
    /**
     * 生成期末结转凭证
     */
    @PostMapping("/carryforward/generate-voucher")
    public Result<String> generateCarryforwardVoucher(@RequestBody GenerateVoucherDto dto) {
        return Result.success(settlementService.generateCarryforwardVoucher(dto));
    }
    
    /**
     * 删除期末结转凭证
     */
    @DeleteMapping("/carryforward/delete/{voucherId}")
    public Result<String> deleteCarryforwardVoucher(
            @RequestParam String bookId,
            @PathVariable String voucherId) {
        return Result.success(settlementService.deleteCarryforwardVoucher(bookId, voucherId));
    }
}

