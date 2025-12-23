package com.example.cursor_cash.csubooks.cashier.controller;

import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.csubooks.cashier.dto.*;
import com.example.cursor_cash.csubooks.cashier.entity.*;
import com.example.cursor_cash.csubooks.cashier.service.CashierCsuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * CSUBooks 出纳模块接口
 */
@RestController
@RequestMapping("/journal")
@RequiredArgsConstructor
@Slf4j
public class CashierCsuController {
    
    private final CashierCsuService cashierService;
    
    // ==================== 账户管理接口 ====================
    
    /**
     * 分页查询账户列表
     */
    @GetMapping("/account/fetch")
    public Result<Page<JournalAccountEntity>> getAccountPage(
            @RequestParam String bookId,
            @RequestParam(required = false) String accCode,
            @RequestParam(required = false) String accName,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        JournalAccountPageDto dto = new JournalAccountPageDto();
        dto.setBookId(bookId);
        dto.setAccCode(accCode);
        dto.setAccName(accName);
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        return Result.success(cashierService.getAccountPage(dto));
    }
    
    /**
     * 查询所有账户
     */
    @GetMapping("/account/findAll")
    public Result<List<JournalAccountEntity>> getAllAccounts(@RequestParam String bookId) {
        return Result.success(cashierService.getAllAccounts(bookId));
    }
    
    /**
     * 所有账户余额汇总
     */
    @GetMapping("/account/allBalance")
    public Result<BigDecimal> getAllBalance(@RequestParam String bookId) {
        return Result.success(cashierService.getAllBalance(bookId));
    }
    
    /**
     * 根据ID查询账户
     */
    @GetMapping("/account/get/{id}")
    public Result<JournalAccountEntity> getAccountById(@PathVariable String id) {
        return Result.success(cashierService.getAccountById(id));
    }
    
    /**
     * 新增账户
     */
    @PostMapping("/account/add")
    public Result<JournalAccountEntity> addAccount(@RequestBody JournalAccountDto dto) {
        return Result.success(cashierService.saveAccount(dto));
    }
    
    /**
     * 更新账户
     */
    @PutMapping("/account/update")
    public Result<JournalAccountEntity> updateAccount(@RequestBody JournalAccountDto dto) {
        return Result.success(cashierService.updateAccount(dto));
    }
    
    /**
     * 删除账户
     */
    @DeleteMapping("/account/delete")
    public Result<String> deleteAccounts(@RequestParam List<String> ids) {
        cashierService.deleteAccounts(ids);
        return Result.success("删除成功");
    }
    
    // ==================== 日记账分录接口 ====================
    
    /**
     * 分页查询日记账分录
     */
    @GetMapping("/entry/fetch")
    public Result<Page<JournalEntryEntity>> getEntryPage(
            @RequestParam String bookId,
            @RequestParam(required = false) String accId,
            @RequestParam(required = false) String accCode,
            @RequestParam(required = false) String accName,
            @RequestParam(required = false) String remark,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        JournalEntryPageDto dto = new JournalEntryPageDto();
        dto.setBookId(bookId);
        dto.setAccId(accId);
        dto.setAccCode(accCode);
        dto.setAccName(accName);
        dto.setRemark(remark);
        if (startDate != null) {
            dto.setStartDate(java.time.LocalDateTime.parse(startDate));
        }
        if (endDate != null) {
            dto.setEndDate(java.time.LocalDateTime.parse(endDate));
        }
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        return Result.success(cashierService.getEntryPage(dto));
    }
    
    /**
     * 根据ID查询分录
     */
    @GetMapping("/entry/get/{id}")
    public Result<JournalEntryEntity> getEntryById(@PathVariable String id) {
        return Result.success(cashierService.getEntryById(id));
    }
    
    /**
     * 新增日记账分录
     */
    @PostMapping("/entry/add")
    public Result<JournalEntryEntity> addEntry(@RequestBody JournalEntryDto dto) {
        return Result.success(cashierService.saveEntry(dto));
    }
    
    /**
     * 更新日记账分录
     */
    @PutMapping("/entry/update")
    public Result<JournalEntryEntity> updateEntry(@RequestBody JournalEntryDto dto) {
        return Result.success(cashierService.updateEntry(dto));
    }
    
    /**
     * 删除日记账分录
     */
    @DeleteMapping("/entry/delete")
    public Result<String> deleteEntries(@RequestParam List<String> ids) {
        cashierService.deleteEntries(ids);
        return Result.success("删除成功");
    }
    
    // ==================== 日记账汇总接口 ====================
    
    /**
     * 分页查询日记账汇总
     */
    @GetMapping("/summary/fetch")
    public Result<Page<JournalSummaryEntity>> getSummaryPage(
            @RequestParam String bookId,
            @RequestParam(required = false) Integer yearPeriod,
            @RequestParam(required = false) String accCode,
            @RequestParam(required = false) String accName,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        JournalSummaryPageDto dto = new JournalSummaryPageDto();
        dto.setBookId(bookId);
        dto.setYearPeriod(yearPeriod);
        dto.setAccCode(accCode);
        dto.setAccName(accName);
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        return Result.success(cashierService.getSummaryPage(dto));
    }
    
    /**
     * 汇总账户（结账）
     */
    @GetMapping("/summary/summaryAccount")
    public Result<String> summaryAccount(@RequestParam String bookId,
                                         @RequestParam Integer yearPeriod) {
        JournalSummaryDto dto = new JournalSummaryDto();
        dto.setBookId(bookId);
        dto.setYearPeriod(yearPeriod);
        return Result.success(cashierService.summaryAccount(dto));
    }
    
    /**
     * 删除汇总记录
     */
    @DeleteMapping("/summary/delete")
    public Result<String> deleteSummaries(@RequestParam List<String> ids) {
        cashierService.deleteSummaries(ids);
        return Result.success("删除成功");
    }
}

