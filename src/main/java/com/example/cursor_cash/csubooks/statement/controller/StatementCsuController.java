package com.example.cursor_cash.csubooks.statement.controller;

import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.csubooks.statement.dto.StatementParamsDto;
import com.example.cursor_cash.csubooks.statement.dto.VoucherItemPageDto;
import com.example.cursor_cash.csubooks.statement.entity.*;
import com.example.cursor_cash.csubooks.statement.service.StatementCsuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CSUBooks 报表接口（三大主要报表和明细账）
 */
@RestController
@RequestMapping("/statement")
@RequiredArgsConstructor
@Slf4j
public class StatementCsuController {
    
    private final StatementCsuService statementService;
    
    /**
     * 查询现金流量表
     */
    @GetMapping("/cash-flow")
    public Result<List<StatementCashFlowEntity>> getCashFlow(
            @RequestParam String bookId,
            @RequestParam String reportDateStr,
            @RequestParam(required = false, defaultValue = "month") String periodType) {
        StatementParamsDto dto = new StatementParamsDto();
        dto.setBookId(bookId);
        dto.setReportDateStr(reportDateStr);
        dto.setPeriodType(periodType);
        return Result.success(statementService.getCashFlow(dto));
    }
    
    /**
     * 查询利润表
     */
    @GetMapping("/income")
    public Result<StatementIncomeEntity> getIncome(
            @RequestParam String bookId,
            @RequestParam String reportDate,
            @RequestParam(required = false, defaultValue = "month") String periodType) {
        StatementParamsDto dto = new StatementParamsDto();
        dto.setBookId(bookId);
        dto.setReportDate(reportDate);
        dto.setPeriodType(periodType);
        return Result.success(statementService.getIncome(dto));
    }
    
    /**
     * 查询资产负债表
     */
    @GetMapping("/balance-sheet")
    public Result<StatementBalanceSheetEntity> getBalanceSheet(
            @RequestParam String bookId,
            @RequestParam String reportDate,
            @RequestParam(required = false, defaultValue = "month") String periodType) {
        StatementParamsDto dto = new StatementParamsDto();
        dto.setBookId(bookId);
        dto.setReportDate(reportDate);
        dto.setPeriodType(periodType);
        return Result.success(statementService.getBalanceSheet(dto));
    }
    
    /**
     * 查询科目余额表
     */
    @GetMapping("/subject-balance")
    public Result<List<StatementSubjectBalanceEntity>> getSubjectBalance(
            @RequestParam String bookId,
            @RequestParam String reportDate,
            @RequestParam(required = false, defaultValue = "month") String periodType) {
        StatementParamsDto dto = new StatementParamsDto();
        dto.setBookId(bookId);
        dto.setReportDate(reportDate);
        dto.setPeriodType(periodType);
        return Result.success(statementService.getSubjectBalance(dto));
    }
    
    /**
     * 明细账查询（凭证明细）
     */
    @GetMapping("/sub-ledger")
    public Result<Page<VoucherItemVo>> getSubLedger(
            @RequestParam String bookId,
            @RequestParam(required = false) String subjectId,
            @RequestParam(required = false) String subjectCode,
            @RequestParam(required = false) String summary,
            @RequestParam(required = false) String voucherId,
            @RequestParam(required = false) String[] belongDateRange,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        VoucherItemPageDto dto = new VoucherItemPageDto();
        dto.setBookId(bookId);
        dto.setSubjectId(subjectId);
        dto.setSubjectCode(subjectCode);
        dto.setSummary(summary);
        dto.setVoucherId(voucherId);
        dto.setBelongDateRange(belongDateRange);
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        return Result.success(statementService.getSubLedger(dto));
    }
}



