package com.example.cursor_cash.csubooks.statement.service;

import com.example.cursor_cash.csubooks.statement.dto.StatementParamsDto;
import com.example.cursor_cash.csubooks.statement.dto.VoucherItemPageDto;
import com.example.cursor_cash.csubooks.statement.entity.*;
import com.example.cursor_cash.csubooks.statement.repository.*;
import com.example.cursor_cash.csubooks.voucher.entity.VoucherItemEntity;
import com.example.cursor_cash.csubooks.voucher.repository.VoucherItemRepository;
import com.example.cursor_cash.csubooks.voucher.repository.VoucherRepository;
import com.example.cursor_cash.common.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CSUBooks 报表模块服务（简化版，只保留三大主要报表和明细账查询功能）
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StatementCsuService {
    
    private final StatementCashFlowRepository cashFlowRepository;
    private final StatementIncomeRepository incomeRepository;
    private final StatementBalanceSheetRepository balanceSheetRepository;
    private final StatementSubjectBalanceRepository subjectBalanceRepository;
    private final VoucherItemRepository voucherItemRepository;
    private final VoucherRepository voucherRepository;
    
    /**
     * 查询现金流量表
     */
    @Transactional(readOnly = true)
    public List<StatementCashFlowEntity> getCashFlow(StatementParamsDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        if (!StringUtils.hasText(dto.getReportDateStr())) {
            throw new BusinessException(400, "报表日期不能为空");
        }
        
        LocalDate reportDate = LocalDate.parse(dto.getReportDateStr(), DateTimeFormatter.ISO_DATE);
        StatementCashFlowEntity.PeriodType periodType = parsePeriodType(dto.getPeriodType());
        
        return cashFlowRepository.findByBookIdAndReportDateAndPeriodTypeAndDeletedOrderBySortIndexAsc(
                dto.getBookId(), reportDate, periodType, "n");
    }
    
    /**
     * 查询利润表
     */
    @Transactional(readOnly = true)
    public StatementIncomeEntity getIncome(StatementParamsDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        if (!StringUtils.hasText(dto.getReportDate())) {
            throw new BusinessException(400, "报表期间不能为空");
        }
        if (!StringUtils.hasText(dto.getPeriodType())) {
            throw new BusinessException(400, "报表周期不能为空");
        }
        
        StatementIncomeEntity.PeriodType periodType = parseIncomePeriodType(dto.getPeriodType());
        String yearPeriod = parseYearPeriod(dto.getReportDate());
        
        return incomeRepository.findByBookIdAndYearPeriodAndPeriodTypeAndDeleted(
                dto.getBookId(), yearPeriod, periodType, "n")
                .orElse(null);
    }
    
    /**
     * 查询资产负债表
     */
    @Transactional(readOnly = true)
    public StatementBalanceSheetEntity getBalanceSheet(StatementParamsDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        if (!StringUtils.hasText(dto.getReportDate())) {
            throw new BusinessException(400, "报表期间不能为空");
        }
        if (!StringUtils.hasText(dto.getPeriodType())) {
            throw new BusinessException(400, "报表周期不能为空");
        }
        
        StatementBalanceSheetEntity.PeriodType periodType = parseBalanceSheetPeriodType(dto.getPeriodType());
        String yearPeriod = parseYearPeriod(dto.getReportDate());
        
        return balanceSheetRepository.findByBookIdAndYearPeriodAndPeriodTypeAndDeleted(
                dto.getBookId(), yearPeriod, periodType, "n")
                .orElse(null);
    }
    
    /**
     * 查询科目余额表
     */
    @Transactional(readOnly = true)
    public List<StatementSubjectBalanceEntity> getSubjectBalance(StatementParamsDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        if (!StringUtils.hasText(dto.getReportDate())) {
            throw new BusinessException(400, "报表期间不能为空");
        }
        if (!StringUtils.hasText(dto.getPeriodType())) {
            throw new BusinessException(400, "报表周期不能为空");
        }
        
        StatementSubjectBalanceEntity.PeriodType periodType = parseSubjectBalancePeriodType(dto.getPeriodType());
        String yearPeriod = parseYearPeriod(dto.getReportDate());
        
        return subjectBalanceRepository.findByBookIdAndYearPeriodAndPeriodTypeAndDeletedOrderBySubjectCodeAsc(
                dto.getBookId(), yearPeriod, periodType, "n");
    }
    
    /**
     * 明细账查询（凭证明细）
     */
    @Transactional(readOnly = true)
    public Page<VoucherItemVo> getSubLedger(VoucherItemPageDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        
        Pageable pageable = PageRequest.of(
                dto.getPageNum() != null && dto.getPageNum() > 0 ? dto.getPageNum() - 1 : 0,
                dto.getPageSize() != null && dto.getPageSize() > 0 ? dto.getPageSize() : 20,
                Sort.by(Sort.Direction.ASC, "voucherDate", "num"));
        
        Specification<VoucherItemEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            
            // 账套ID
            predicates.getExpressions().add(cb.equal(root.get("bookId"), dto.getBookId()));
            
            // 科目ID
            if (StringUtils.hasText(dto.getSubjectId())) {
                predicates.getExpressions().add(cb.equal(root.get("subjectId"), dto.getSubjectId()));
            }
            
            // 科目编码
            if (StringUtils.hasText(dto.getSubjectCode())) {
                predicates.getExpressions().add(cb.equal(root.get("subjectCode"), dto.getSubjectCode()));
            }
            
            // 摘要
            if (StringUtils.hasText(dto.getSummary())) {
                predicates.getExpressions().add(cb.like(root.get("summary"), "%" + dto.getSummary() + "%"));
            }
            
            // 凭证ID
            if (StringUtils.hasText(dto.getVoucherId())) {
                predicates.getExpressions().add(cb.equal(root.get("voucherId"), dto.getVoucherId()));
            }
            
            // 日期范围
            if (dto.getBelongDateRange() != null && dto.getBelongDateRange().length == 2) {
                LocalDate start = LocalDate.parse(dto.getBelongDateRange[0], DateTimeFormatter.ISO_DATE);
                LocalDate end = LocalDate.parse(dto.getBelongDateRange[1], DateTimeFormatter.ISO_DATE);
                predicates.getExpressions().add(cb.between(root.get("voucherDate"), start, end));
            }
            
            return predicates;
        };
        
        Page<VoucherItemEntity> items = voucherItemRepository.findAll(spec, pageable);
        
        // 转换为 VO
        return items.map(item -> {
            VoucherItemVo vo = new VoucherItemVo();
            vo.setId(item.getId());
            vo.setBookId(item.getBookId());
            vo.setVoucherId(item.getVoucherId());
            vo.setSummary(item.getSummary());
            vo.setSubjectId(item.getSubjectId());
            vo.setSubjectCode(item.getSubjectCode());
            vo.setSubjectName(item.getSubjectName());
            vo.setDebitAmount(item.getDebitAmount());
            vo.setCreditAmount(item.getCreditAmount());
            vo.setNum(item.getNum());
            vo.setPrice(item.getPrice());
            vo.setCarryForward(item.getCarryForward());
            
            // 获取凭证信息
            voucherRepository.findById(item.getVoucherId()).ifPresent(voucher -> {
                vo.setVoucherDate(voucher.getVoucherDate());
                vo.setVoucherWord(voucher.getWord());
                vo.setVoucherWordHead(voucher.getWordHead());
                vo.setVoucherWordNum(voucher.getWordNum());
                vo.setVoucherStatus(voucher.getStatus());
            });
            
            return vo;
        });
    }
    
    // 辅助方法：解析周期类型
    private StatementCashFlowEntity.PeriodType parsePeriodType(String periodType) {
        if (periodType == null) {
            return StatementCashFlowEntity.PeriodType.month;
        }
        try {
            return StatementCashFlowEntity.PeriodType.valueOf(periodType);
        } catch (IllegalArgumentException e) {
            return StatementCashFlowEntity.PeriodType.month;
        }
    }
    
    private StatementIncomeEntity.PeriodType parseIncomePeriodType(String periodType) {
        if (periodType == null) {
            return StatementIncomeEntity.PeriodType.month;
        }
        try {
            return StatementIncomeEntity.PeriodType.valueOf(periodType);
        } catch (IllegalArgumentException e) {
            return StatementIncomeEntity.PeriodType.month;
        }
    }
    
    private StatementBalanceSheetEntity.PeriodType parseBalanceSheetPeriodType(String periodType) {
        if (periodType == null) {
            return StatementBalanceSheetEntity.PeriodType.month;
        }
        try {
            return StatementBalanceSheetEntity.PeriodType.valueOf(periodType);
        } catch (IllegalArgumentException e) {
            return StatementBalanceSheetEntity.PeriodType.month;
        }
    }
    
    private StatementSubjectBalanceEntity.PeriodType parseSubjectBalancePeriodType(String periodType) {
        if (periodType == null) {
            return StatementSubjectBalanceEntity.PeriodType.month;
        }
        try {
            return StatementSubjectBalanceEntity.PeriodType.valueOf(periodType);
        } catch (IllegalArgumentException e) {
            return StatementSubjectBalanceEntity.PeriodType.month;
        }
    }
    
    // 解析年份期间（从 yyyy-MM 格式提取 yyyy-MM）
    private String parseYearPeriod(String reportDate) {
        if (reportDate == null || reportDate.length() < 7) {
            throw new BusinessException(400, "报表日期格式错误，应为 yyyy-MM");
        }
        return reportDate.substring(0, 7); // 取前7位 yyyy-MM
    }
}

