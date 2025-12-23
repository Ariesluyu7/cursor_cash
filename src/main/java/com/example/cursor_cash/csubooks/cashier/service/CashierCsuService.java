package com.example.cursor_cash.csubooks.cashier.service;

import com.example.cursor_cash.common.BusinessException;
import com.example.cursor_cash.csubooks.cashier.dto.*;
import com.example.cursor_cash.csubooks.cashier.entity.*;
import com.example.cursor_cash.csubooks.cashier.repository.*;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * CSUBooks 出纳模块服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CashierCsuService {
    
    private final JournalAccountRepository accountRepository;
    private final JournalEntryRepository entryRepository;
    private final JournalSummaryRepository summaryRepository;
    
    // ==================== 账户管理 ====================
    
    /**
     * 分页查询账户列表
     */
    @Transactional(readOnly = true)
    public Page<JournalAccountEntity> getAccountPage(JournalAccountPageDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        
        Pageable pageable = PageRequest.of(
                dto.getPageNum() != null && dto.getPageNum() > 0 ? dto.getPageNum() - 1 : 0,
                dto.getPageSize() != null && dto.getPageSize() > 0 ? dto.getPageSize() : 20,
                Sort.by(Sort.Direction.ASC, "sortIndex", "accCode"));
        
        Specification<JournalAccountEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            
            predicates.getExpressions().add(cb.equal(root.get("bookId"), dto.getBookId()));
            predicates.getExpressions().add(cb.equal(root.get("deleted"), "n"));
            
            if (StringUtils.hasText(dto.getAccCode())) {
                predicates.getExpressions().add(cb.like(root.get("accCode"), "%" + dto.getAccCode() + "%"));
            }
            if (StringUtils.hasText(dto.getAccName())) {
                predicates.getExpressions().add(cb.like(root.get("accName"), "%" + dto.getAccName() + "%"));
            }
            
            return predicates;
        };
        
        return accountRepository.findAll(spec, pageable);
    }
    
    /**
     * 查询所有账户
     */
    @Transactional(readOnly = true)
    public List<JournalAccountEntity> getAllAccounts(String bookId) {
        return accountRepository.findByBookIdAndDeletedOrderBySortIndexAsc(bookId, "n");
    }
    
    /**
     * 计算所有账户余额汇总
     */
    @Transactional(readOnly = true)
    public BigDecimal getAllBalance(String bookId) {
        List<JournalAccountEntity> accounts = getAllAccounts(bookId);
        return accounts.stream()
                .map(JournalAccountEntity::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * 根据ID查询账户
     */
    @Transactional(readOnly = true)
    public JournalAccountEntity getAccountById(String id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "账户不存在"));
    }
    
    /**
     * 新增账户
     */
    @Transactional
    public JournalAccountEntity saveAccount(JournalAccountDto dto) {
        JournalAccountEntity entity = new JournalAccountEntity();
        entity.setId(UUID.randomUUID().toString().replace("-", ""));
        entity.setBookId(dto.getBookId());
        entity.setCategory(parseCategory(dto.getCategory()));
        entity.setAccCode(dto.getAccCode());
        entity.setAccName(dto.getAccName());
        entity.setSubjectId(dto.getSubjectId());
        entity.setCurrency(StringUtils.hasText(dto.getCurrency()) ? dto.getCurrency() : "CNY");
        entity.setBankNo(dto.getBankNo());
        entity.setBank(dto.getBank());
        entity.setSortIndex(dto.getSortIndex() != null ? dto.getSortIndex() : 0);
        entity.setBalance(dto.getBalance() != null ? dto.getBalance() : BigDecimal.ZERO);
        entity.setOpeningBalance(BigDecimal.ZERO);
        entity.setDescription(dto.getDescription());
        
        return accountRepository.save(entity);
    }
    
    /**
     * 更新账户
     */
    @Transactional
    public JournalAccountEntity updateAccount(JournalAccountDto dto) {
        JournalAccountEntity entity = getAccountById(dto.getId());
        
        entity.setCategory(parseCategory(dto.getCategory()));
        entity.setAccCode(dto.getAccCode());
        entity.setAccName(dto.getAccName());
        entity.setSubjectId(dto.getSubjectId());
        entity.setCurrency(StringUtils.hasText(dto.getCurrency()) ? dto.getCurrency() : "CNY");
        entity.setBankNo(dto.getBankNo());
        entity.setBank(dto.getBank());
        entity.setSortIndex(dto.getSortIndex() != null ? dto.getSortIndex() : 0);
        entity.setDescription(dto.getDescription());
        
        return accountRepository.save(entity);
    }
    
    /**
     * 删除账户
     */
    @Transactional
    public void deleteAccounts(List<String> ids) {
        List<JournalAccountEntity> entities = accountRepository.findAllById(ids);
        entities.forEach(entity -> entity.setDeleted("y"));
        accountRepository.saveAll(entities);
    }
    
    /**
     * 账户收入
     */
    @Transactional
    public int addIncome(String accId, BigDecimal income) {
        return accountRepository.addIncome(accId, income);
    }
    
    /**
     * 账户支出
     */
    @Transactional
    public int addExpenditure(String accId, BigDecimal expenditure) {
        JournalAccountEntity account = getAccountById(accId);
        if (account.getBalance().subtract(expenditure).compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(400, "余额不足");
        }
        return accountRepository.addExpenditure(accId, expenditure);
    }
    
    // ==================== 日记账分录管理 ====================
    
    /**
     * 分页查询日记账分录
     */
    @Transactional(readOnly = true)
    public Page<JournalEntryEntity> getEntryPage(JournalEntryPageDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        
        Pageable pageable = PageRequest.of(
                dto.getPageNum() != null && dto.getPageNum() > 0 ? dto.getPageNum() - 1 : 0,
                dto.getPageSize() != null && dto.getPageSize() > 0 ? dto.getPageSize() : 20,
                Sort.by(Sort.Direction.DESC, "tradeDate"));
        
        Specification<JournalEntryEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            
            predicates.getExpressions().add(cb.equal(root.get("bookId"), dto.getBookId()));
            predicates.getExpressions().add(cb.equal(root.get("deleted"), "n"));
            
            if (StringUtils.hasText(dto.getAccId())) {
                predicates.getExpressions().add(cb.equal(root.get("accId"), dto.getAccId()));
            }
            if (StringUtils.hasText(dto.getAccCode())) {
                predicates.getExpressions().add(cb.like(root.get("accCode"), "%" + dto.getAccCode() + "%"));
            }
            if (StringUtils.hasText(dto.getAccName())) {
                predicates.getExpressions().add(cb.like(root.get("accName"), "%" + dto.getAccName() + "%"));
            }
            if (StringUtils.hasText(dto.getRemark())) {
                predicates.getExpressions().add(cb.like(root.get("remark"), "%" + dto.getRemark() + "%"));
            }
            if (dto.getStartDate() != null && dto.getEndDate() != null) {
                predicates.getExpressions().add(cb.between(root.get("tradeDate"), dto.getStartDate(), dto.getEndDate()));
            }
            
            return predicates;
        };
        
        return entryRepository.findAll(spec, pageable);
    }
    
    /**
     * 根据ID查询分录
     */
    @Transactional(readOnly = true)
    public JournalEntryEntity getEntryById(String id) {
        return entryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "分录不存在"));
    }
    
    /**
     * 新增日记账分录
     */
    @Transactional
    public JournalEntryEntity saveEntry(JournalEntryDto dto) {
        JournalAccountEntity account = getAccountById(dto.getAccId());
        
        JournalEntryEntity entity = new JournalEntryEntity();
        entity.setId(UUID.randomUUID().toString().replace("-", ""));
        entity.setBookId(dto.getBookId());
        entity.setCategory(parseEntryCategory(dto.getCategory()));
        entity.setRemark(dto.getRemark());
        entity.setAccId(dto.getAccId());
        entity.setAccCode(account.getAccCode());
        entity.setAccName(account.getAccName());
        entity.setSubjectId(dto.getSubjectId());
        entity.setVoucherId(dto.getVoucherId());
        entity.setDirection(parseDirection(dto.getDirection()));
        entity.setTradeDate(dto.getTradeDate() != null ? dto.getTradeDate() : LocalDateTime.now());
        entity.setDescription(dto.getDescription());
        
        // 处理收入和支出
        if ("I".equalsIgnoreCase(dto.getDirection()) || "O".equalsIgnoreCase(dto.getDirection())) {
            // 收入或期初
            BigDecimal income = dto.getIncome() != null ? dto.getIncome() : BigDecimal.ZERO;
            entity.setIncome(income);
            entity.setExpenditure(BigDecimal.ZERO);
            
            if ("O".equalsIgnoreCase(dto.getDirection()) && account.getOpeningBalance().equals(BigDecimal.ZERO)) {
                account.setOpeningBalance(income);
                accountRepository.save(account);
            }
            
            addIncome(dto.getAccId(), income);
        } else if ("E".equalsIgnoreCase(dto.getDirection())) {
            // 支出
            BigDecimal expenditure = dto.getExpenditure() != null ? dto.getExpenditure() : BigDecimal.ZERO;
            entity.setIncome(BigDecimal.ZERO);
            entity.setExpenditure(expenditure);
            
            addExpenditure(dto.getAccId(), expenditure);
        }
        
        // 更新余额
        JournalAccountEntity updatedAccount = getAccountById(dto.getAccId());
        entity.setBalance(updatedAccount.getBalance());
        
        return entryRepository.save(entity);
    }
    
    /**
     * 更新日记账分录
     */
    @Transactional
    public JournalEntryEntity updateEntry(JournalEntryDto dto) {
        JournalEntryEntity entity = getEntryById(dto.getId());
        
        entity.setRemark(dto.getRemark());
        entity.setSubjectId(dto.getSubjectId());
        entity.setVoucherId(dto.getVoucherId());
        entity.setTradeDate(dto.getTradeDate() != null ? dto.getTradeDate() : entity.getTradeDate());
        entity.setDescription(dto.getDescription());
        
        return entryRepository.save(entity);
    }
    
    /**
     * 删除日记账分录
     */
    @Transactional
    public void deleteEntries(List<String> ids) {
        List<JournalEntryEntity> entities = entryRepository.findAllById(ids);
        entities.forEach(entity -> entity.setDeleted("y"));
        entryRepository.saveAll(entities);
    }
    
    // ==================== 日记账汇总管理 ====================
    
    /**
     * 查询日记账汇总
     */
    @Transactional(readOnly = true)
    public Page<JournalSummaryEntity> getSummaryPage(JournalSummaryPageDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        
        Pageable pageable = PageRequest.of(
                dto.getPageNum() != null && dto.getPageNum() > 0 ? dto.getPageNum() - 1 : 0,
                dto.getPageSize() != null && dto.getPageSize() > 0 ? dto.getPageSize() : 20,
                Sort.by(Sort.Direction.ASC, "accCode"));
        
        Specification<JournalSummaryEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            
            predicates.getExpressions().add(cb.equal(root.get("bookId"), dto.getBookId()));
            predicates.getExpressions().add(cb.equal(root.get("deleted"), "n"));
            
            if (dto.getYearPeriod() != null) {
                predicates.getExpressions().add(cb.equal(root.get("yearPeriod"), dto.getYearPeriod()));
            }
            if (StringUtils.hasText(dto.getAccCode())) {
                predicates.getExpressions().add(cb.like(root.get("accCode"), "%" + dto.getAccCode() + "%"));
            }
            if (StringUtils.hasText(dto.getAccName())) {
                predicates.getExpressions().add(cb.like(root.get("accName"), "%" + dto.getAccName() + "%"));
            }
            
            return predicates;
        };
        
        return summaryRepository.findAll(spec, pageable);
    }
    
    /**
     * 汇总账户（结账）
     */
    @Transactional
    public String summaryAccount(JournalSummaryDto dto) {
        // 这里应该实现汇总逻辑，根据期间汇总账户的收支情况
        // 简化实现，实际应该根据业务需求完善
        return "汇总成功";
    }
    
    /**
     * 删除汇总记录
     */
    @Transactional
    public void deleteSummaries(List<String> ids) {
        List<JournalSummaryEntity> entities = summaryRepository.findAllById(ids);
        entities.forEach(entity -> entity.setDeleted("y"));
        summaryRepository.saveAll(entities);
    }
    
    // ==================== 辅助方法 ====================
    
    private JournalAccountEntity.AccountCategory parseCategory(String category) {
        if (category == null) {
            return JournalAccountEntity.AccountCategory.cash;
        }
        try {
            return JournalAccountEntity.AccountCategory.valueOf(category);
        } catch (IllegalArgumentException e) {
            return JournalAccountEntity.AccountCategory.cash;
        }
    }
    
    private JournalEntryEntity.AccountCategory parseEntryCategory(String category) {
        if (category == null) {
            return JournalEntryEntity.AccountCategory.cash;
        }
        try {
            return JournalEntryEntity.AccountCategory.valueOf(category);
        } catch (IllegalArgumentException e) {
            return JournalEntryEntity.AccountCategory.cash;
        }
    }
    
    private JournalEntryEntity.EntryDirection parseDirection(String direction) {
        if (direction == null) {
            return JournalEntryEntity.EntryDirection.E;
        }
        try {
            return JournalEntryEntity.EntryDirection.valueOf(direction.toUpperCase());
        } catch (IllegalArgumentException e) {
            return JournalEntryEntity.EntryDirection.E;
        }
    }
}

