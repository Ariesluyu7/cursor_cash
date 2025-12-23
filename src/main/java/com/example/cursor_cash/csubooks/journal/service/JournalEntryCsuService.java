package com.example.cursor_cash.csubooks.journal.service;

import com.example.cursor_cash.common.BusinessException;
import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.csubooks.journal.entity.JournalAccountEntity;
import com.example.cursor_cash.csubooks.journal.entity.JournalEntryEntity;
import com.example.cursor_cash.csubooks.journal.repository.JournalAccountRepository;
import com.example.cursor_cash.csubooks.journal.repository.JournalEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 日记账服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class JournalEntryCsuService {
    
    private final JournalEntryRepository journalEntryRepository;
    private final JournalAccountRepository journalAccountRepository;
    // 注意：如果需要结账检查，需要注入 SettlementService，这里暂时简化
    
    /**
     * 分页查询日记账
     */
    @Transactional(readOnly = true)
    public Result<Page<JournalEntryEntity>> fetch(String bookId, LocalDateTime startDate, LocalDateTime endDate, 
                                                   String accId, Pageable pageable) {
        Specification<JournalEntryEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("bookId"), bookId));
            predicates.add(cb.equal(root.get("deleted"), "n"));
            
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("tradeDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("tradeDate"), endDate));
            }
            if (accId != null && !accId.isEmpty()) {
                predicates.add(cb.equal(root.get("accId"), accId));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        Page<JournalEntryEntity> page = journalEntryRepository.findAll(spec, pageable);
        return Result.success(page);
    }
    
    /**
     * 根据ID查询日记账
     */
    @Transactional(readOnly = true)
    public Result<JournalEntryEntity> getById(String id) {
        Optional<JournalEntryEntity> entry = journalEntryRepository.findByIdAndDeleted(id, "n");
        if (entry.isPresent()) {
            return Result.success(entry.get());
        } else {
            return Result.notFound("日记账不存在");
        }
    }
    
    /**
     * 新增日记账
     */
    public Result<String> add(JournalEntryEntity entry, String bookId, String userId) {
        // 判断账期是否结账（简化版，实际应该调用 SettlementService.check）
        // String period = entry.getTradeDate().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        // TODO: 调用 settlementService.check(bookId, period)
        
        if (entry.getTradeDate() == null) {
            entry.setTradeDate(LocalDateTime.now());
        }
        
        entry.setId(UUID.randomUUID().toString().replace("-", ""));
        entry.setBookId(bookId);
        entry.setCreatedBy(userId);
        entry.setCreatedDate(LocalDateTime.now());
        entry.setDeleted("n");
        
        // 获取账户信息
        JournalAccountEntity account = journalAccountRepository.findByIdAndDeleted(entry.getAccId(), "n")
                .orElseThrow(() -> new BusinessException(404, "账户不存在"));
        
        entry.setAccCode(account.getAccCode());
        entry.setAccName(account.getAccName());
        entry.setCategory(account.getCategory());
        
        // 处理收入和支出
        BigDecimal newBalance = account.getBalance();
        
        if ("i".equalsIgnoreCase(entry.getDirection()) || "o".equalsIgnoreCase(entry.getDirection())) {
            // 收入或期初
            entry.setExpenditure(null);
            if (entry.getIncome() == null || entry.getIncome().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException(400, "收入金额必须大于0");
            }
            
            if ("o".equalsIgnoreCase(entry.getDirection()) && 
                (account.getOpeningBalance() == null || account.getOpeningBalance().equals(BigDecimal.ZERO))) {
                account.setOpeningBalance(entry.getIncome());
                journalAccountRepository.save(account);
            }
            
            // 增加账户余额
            journalAccountRepository.income(entry.getAccId(), entry.getIncome());
            // 重新获取账户以获取最新余额
            JournalAccountEntity updatedAccount = journalAccountRepository.findByIdAndDeleted(entry.getAccId(), "n")
                    .orElseThrow(() -> new BusinessException(404, "账户不存在"));
            newBalance = updatedAccount.getBalance();
            
        } else if ("e".equalsIgnoreCase(entry.getDirection())) {
            // 支出
            entry.setIncome(null);
            if (entry.getExpenditure() == null || entry.getExpenditure().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException(400, "支出金额必须大于0");
            }
            
            // 检查余额是否充足
            if (account.getBalance().subtract(entry.getExpenditure()).compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException(400, "余额不足！当前余额：" + account.getBalance());
            }
            
            // 减少账户余额
            journalAccountRepository.expenditure(entry.getAccId(), entry.getExpenditure());
            // 重新获取账户以获取最新余额
            JournalAccountEntity updatedAccount = journalAccountRepository.findByIdAndDeleted(entry.getAccId(), "n")
                    .orElseThrow(() -> new BusinessException(404, "账户不存在"));
            newBalance = updatedAccount.getBalance();
        } else {
            throw new BusinessException(400, "方向参数错误，必须是 I（收入）、E（支出）或 O（期初）");
        }
        
        // 设置余额
        entry.setBalance(newBalance);
        
        journalEntryRepository.save(entry);
        return Result.success("新增成功");
    }
    
    /**
     * 更新日记账
     */
    public Result<String> update(JournalEntryEntity entry, String userId) {
        JournalEntryEntity existingEntry = journalEntryRepository.findByIdAndDeleted(entry.getId(), "n")
                .orElseThrow(() -> new BusinessException(404, "日记账不存在"));
        
        // 判断账期是否结账（简化版）
        // String period = existingEntry.getTradeDate().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        // TODO: 调用 settlementService.check(entry.getBookId(), period)
        
        // 先回退原操作
        JournalAccountEntity account = journalAccountRepository.findByIdAndDeleted(existingEntry.getAccId(), "n")
                .orElseThrow(() -> new BusinessException(404, "账户不存在"));
        
        if ("i".equalsIgnoreCase(existingEntry.getDirection()) || "o".equalsIgnoreCase(existingEntry.getDirection())) {
            // 回退收入
            journalAccountRepository.expenditure(existingEntry.getAccId(), existingEntry.getIncome());
        } else if ("e".equalsIgnoreCase(existingEntry.getDirection())) {
            // 回退支出
            journalAccountRepository.income(existingEntry.getAccId(), existingEntry.getExpenditure());
        }
        
        // 更新字段
        existingEntry.setRemark(entry.getRemark());
        existingEntry.setDirection(entry.getDirection());
        existingEntry.setTradeDate(entry.getTradeDate() != null ? entry.getTradeDate() : existingEntry.getTradeDate());
        existingEntry.setDescription(entry.getDescription());
        existingEntry.setModifiedBy(userId);
        existingEntry.setModifiedDate(LocalDateTime.now());
        
        // 重新计算余额
        if ("i".equalsIgnoreCase(entry.getDirection()) || "o".equalsIgnoreCase(entry.getDirection())) {
            existingEntry.setIncome(entry.getIncome());
            existingEntry.setExpenditure(null);
            journalAccountRepository.income(existingEntry.getAccId(), entry.getIncome());
        } else if ("e".equalsIgnoreCase(entry.getDirection())) {
            existingEntry.setExpenditure(entry.getExpenditure());
            existingEntry.setIncome(null);
            // 重新获取账户以检查余额
            JournalAccountEntity updatedAccount = journalAccountRepository.findByIdAndDeleted(existingEntry.getAccId(), "n")
                    .orElseThrow(() -> new BusinessException(404, "账户不存在"));
            if (updatedAccount.getBalance().subtract(entry.getExpenditure()).compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException(400, "余额不足！");
            }
            journalAccountRepository.expenditure(existingEntry.getAccId(), entry.getExpenditure());
        }
        
        // 重新获取账户以获取最新余额
        JournalAccountEntity finalAccount = journalAccountRepository.findByIdAndDeleted(existingEntry.getAccId(), "n")
                .orElseThrow(() -> new BusinessException(404, "账户不存在"));
        BigDecimal newBalance = finalAccount.getBalance();
        
        existingEntry.setBalance(newBalance);
        
        journalEntryRepository.save(existingEntry);
        return Result.success("修改成功");
    }
    
    /**
     * 删除日记账
     */
    public Result<String> delete(String id) {
        JournalEntryEntity entry = journalEntryRepository.findByIdAndDeleted(id, "n")
                .orElseThrow(() -> new BusinessException(404, "日记账不存在"));
        
        // 判断账期是否结账（简化版）
        // String period = entry.getTradeDate().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        // TODO: 调用 settlementService.check(entry.getBookId(), period)
        
        // 回退账户余额
        JournalAccountEntity account = journalAccountRepository.findByIdAndDeleted(entry.getAccId(), "n")
                .orElseThrow(() -> new BusinessException(404, "账户不存在"));
        
        if ("i".equalsIgnoreCase(entry.getDirection()) || "o".equalsIgnoreCase(entry.getDirection())) {
            // 回退收入
            journalAccountRepository.expenditure(entry.getAccId(), entry.getIncome());
        } else if ("e".equalsIgnoreCase(entry.getDirection())) {
            // 回退支出
            journalAccountRepository.income(entry.getAccId(), entry.getExpenditure());
        }
        
        entry.setDeleted("y");
        entry.setModifiedDate(LocalDateTime.now());
        journalEntryRepository.save(entry);
        
        return Result.success("删除成功");
    }
    
    /**
     * 根据账户ID查询日记账
     */
    @Transactional(readOnly = true)
    public Result<List<JournalEntryEntity>> findByAccId(String accId) {
        List<JournalEntryEntity> entries = journalEntryRepository.findByAccIdAndDeletedOrderByTradeDateDesc(accId, "n");
        return Result.success(entries);
    }
    
    /**
     * 根据凭证ID查询日记账
     */
    @Transactional(readOnly = true)
    public Result<List<JournalEntryEntity>> findByVoucherId(String voucherId) {
        List<JournalEntryEntity> entries = journalEntryRepository.findByVoucherIdAndDeleted(voucherId, "n");
        return Result.success(entries);
    }
}

