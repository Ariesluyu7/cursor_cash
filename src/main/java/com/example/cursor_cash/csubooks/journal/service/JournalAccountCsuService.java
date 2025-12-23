package com.example.cursor_cash.csubooks.journal.service;

import com.example.cursor_cash.common.BusinessException;
import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.csubooks.journal.entity.JournalAccountEntity;
import com.example.cursor_cash.csubooks.journal.repository.JournalAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 账户服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class JournalAccountCsuService {
    
    private final JournalAccountRepository journalAccountRepository;
    
    /**
     * 分页查询账户
     */
    @Transactional(readOnly = true)
    public Result<Page<JournalAccountEntity>> fetch(String bookId, Pageable pageable) {
        Page<JournalAccountEntity> page = journalAccountRepository.findByBookIdAndDeleted(bookId, "n", pageable);
        return Result.success(page);
    }
    
    /**
     * 查询所有账户
     */
    @Transactional(readOnly = true)
    public Result<List<JournalAccountEntity>> findAll(String bookId) {
        List<JournalAccountEntity> accounts = journalAccountRepository.findByBookIdAndDeletedOrderBySortIndexAsc(bookId, "n");
        return Result.success(accounts);
    }
    
    /**
     * 根据ID查询账户
     */
    @Transactional(readOnly = true)
    public Result<JournalAccountEntity> getById(String id) {
        Optional<JournalAccountEntity> account = journalAccountRepository.findByIdAndDeleted(id, "n");
        if (account.isPresent()) {
            return Result.success(account.get());
        } else {
            return Result.notFound("账户不存在");
        }
    }
    
    /**
     * 新增账户
     */
    public Result<String> add(JournalAccountEntity account, String bookId, String userId) {
        account.setId(UUID.randomUUID().toString().replace("-", ""));
        account.setBookId(bookId);
        account.setCreatedBy(userId);
        account.setCreatedDate(LocalDateTime.now());
        account.setDeleted("n");
        
        if (account.getOpeningBalance() == null) {
            account.setOpeningBalance(BigDecimal.ZERO);
        }
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        
        journalAccountRepository.save(account);
        return Result.success("新增成功");
    }
    
    /**
     * 更新账户
     */
    public Result<String> update(JournalAccountEntity account, String userId) {
        JournalAccountEntity existingAccount = journalAccountRepository.findByIdAndDeleted(account.getId(), "n")
                .orElseThrow(() -> new BusinessException(404, "账户不存在"));
        
        // 更新字段
        existingAccount.setAccCode(account.getAccCode());
        existingAccount.setAccName(account.getAccName());
        existingAccount.setCategory(account.getCategory());
        existingAccount.setSubjectId(account.getSubjectId());
        existingAccount.setCurrency(account.getCurrency());
        existingAccount.setBankNo(account.getBankNo());
        existingAccount.setBank(account.getBank());
        existingAccount.setSortIndex(account.getSortIndex());
        existingAccount.setDescription(account.getDescription());
        existingAccount.setModifiedBy(userId);
        existingAccount.setModifiedDate(LocalDateTime.now());
        
        journalAccountRepository.save(existingAccount);
        return Result.success("修改成功");
    }
    
    /**
     * 删除账户
     */
    public Result<String> delete(String id) {
        JournalAccountEntity account = journalAccountRepository.findByIdAndDeleted(id, "n")
                .orElseThrow(() -> new BusinessException(404, "账户不存在"));
        
        account.setDeleted("y");
        account.setModifiedDate(LocalDateTime.now());
        journalAccountRepository.save(account);
        return Result.success("删除成功");
    }
    
    /**
     * 收入：增加账户余额
     */
    @Transactional
    public int income(String accId, BigDecimal income) {
        if (income == null || income.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(400, "收入金额必须大于0");
        }
        return journalAccountRepository.income(accId, income);
    }
    
    /**
     * 支出：减少账户余额
     */
    @Transactional
    public int expenditure(String accId, BigDecimal expenditure) {
        if (expenditure == null || expenditure.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(400, "支出金额必须大于0");
        }
        
        // 检查余额是否充足
        JournalAccountEntity account = journalAccountRepository.findByIdAndDeleted(accId, "n")
                .orElseThrow(() -> new BusinessException(404, "账户不存在"));
        
        if (account.getBalance().subtract(expenditure).compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(400, "余额不足！当前余额：" + account.getBalance());
        }
        
        return journalAccountRepository.expenditure(accId, expenditure);
    }
    
    /**
     * 结账：本期期初余额=余额
     */
    @Transactional
    public int checkout(String bookId) {
        return journalAccountRepository.checkout(bookId);
    }
    
    /**
     * 所有账户余额汇总
     */
    @Transactional(readOnly = true)
    public Result<BigDecimal> allBalance(String bookId) {
        BigDecimal totalBalance = journalAccountRepository.sumBalanceByBookId(bookId);
        return Result.success(totalBalance);
    }
    
    /**
     * 根据账户类型查询
     */
    @Transactional(readOnly = true)
    public Result<List<JournalAccountEntity>> findByCategory(String bookId, String category) {
        List<JournalAccountEntity> accounts = journalAccountRepository.findByBookIdAndCategoryAndDeleted(bookId, category, "n");
        return Result.success(accounts);
    }
}



