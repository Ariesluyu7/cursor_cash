package com.example.cursor_cash.service;

import com.example.cursor_cash.common.BusinessException;
import com.example.cursor_cash.entity.AccountingSubject;
import com.example.cursor_cash.repository.AccountingSubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 会计科目服务类
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AccountingSubjectService {
    
    private final AccountingSubjectRepository accountingSubjectRepository;
    
    /**
     * 创建会计科目
     */
    public AccountingSubject createSubject(AccountingSubject subject) {
        // 检查科目编码是否已存在
        if (accountingSubjectRepository.existsByCode(subject.getCode())) {
            throw new BusinessException(400, "科目编码已存在");
        }
        
        // 如果有父科目，验证父科目是否存在
        if (subject.getParent() != null) {
            AccountingSubject parent = accountingSubjectRepository.findById(subject.getParent().getId())
                    .orElseThrow(() -> new BusinessException(404, "父科目不存在"));
            
            // 设置科目级别
            subject.setLevel(parent.getLevel() + 1);
            
            // 将父科目设置为非叶子节点
            if (parent.getIsLeaf()) {
                parent.setIsLeaf(false);
                accountingSubjectRepository.save(parent);
            }
        } else {
            // 根科目级别为1
            subject.setLevel(1);
        }
        
        return accountingSubjectRepository.save(subject);
    }
    
    /**
     * 更新会计科目
     */
    public AccountingSubject updateSubject(AccountingSubject subject) {
        AccountingSubject existingSubject = accountingSubjectRepository.findById(subject.getId())
                .orElseThrow(() -> new BusinessException(404, "科目不存在"));
        
        // 检查科目编码是否被其他科目使用
        if (!existingSubject.getCode().equals(subject.getCode()) && 
            accountingSubjectRepository.existsByCode(subject.getCode())) {
            throw new BusinessException(400, "科目编码已存在");
        }
        
        // 更新科目信息
        existingSubject.setCode(subject.getCode());
        existingSubject.setName(subject.getName());
        existingSubject.setCategory(subject.getCategory());
        existingSubject.setSubCategory(subject.getSubCategory());
        existingSubject.setBalanceDirection(subject.getBalanceDirection());
        existingSubject.setStatus(subject.getStatus());
        existingSubject.setSortOrder(subject.getSortOrder());
        
        return accountingSubjectRepository.save(existingSubject);
    }
    
    /**
     * 根据ID查找科目
     */
    @Transactional(readOnly = true)
    public Optional<AccountingSubject> findById(Long id) {
        return accountingSubjectRepository.findById(id);
    }
    
    /**
     * 根据科目编码查找科目
     */
    @Transactional(readOnly = true)
    public Optional<AccountingSubject> findByCode(String code) {
        return accountingSubjectRepository.findByCode(code);
    }
    
    /**
     * 获取根科目（一级科目）
     */
    @Transactional(readOnly = true)
    public List<AccountingSubject> getRootSubjects() {
        return accountingSubjectRepository.findByParentIsNullAndStatusOrderBySortOrder(true);
    }
    
    /**
     * 根据父科目获取子科目
     */
    @Transactional(readOnly = true)
    public List<AccountingSubject> getChildrenSubjects(Long parentId) {
        AccountingSubject parent = accountingSubjectRepository.findById(parentId)
                .orElseThrow(() -> new BusinessException(404, "父科目不存在"));
        
        return accountingSubjectRepository.findByParentAndStatus(parent, true);
    }
    
    /**
     * 根据科目类别获取科目
     */
    @Transactional(readOnly = true)
    public List<AccountingSubject> getSubjectsByCategory(AccountingSubject.SubjectCategory category) {
        return accountingSubjectRepository.findByCategoryAndStatusOrderBySortOrder(category, true);
    }
    
    /**
     * 根据科目子类别获取科目
     */
    @Transactional(readOnly = true)
    public List<AccountingSubject> getSubjectsBySubCategory(AccountingSubject.SubjectSubCategory subCategory) {
        return accountingSubjectRepository.findBySubCategoryAndStatusOrderBySortOrder(subCategory, true);
    }
    
    /**
     * 根据科目级别获取科目
     */
    @Transactional(readOnly = true)
    public List<AccountingSubject> getSubjectsByLevel(Integer level) {
        return accountingSubjectRepository.findByLevelAndStatusOrderBySortOrder(level, true);
    }
    
    /**
     * 获取叶子科目（最底层科目）
     */
    @Transactional(readOnly = true)
    public List<AccountingSubject> getLeafSubjects() {
        return accountingSubjectRepository.findByIsLeafAndStatusOrderBySortOrder(true, true);
    }
    
    /**
     * 根据科目名称模糊查询
     */
    @Transactional(readOnly = true)
    public List<AccountingSubject> searchByName(String name) {
        return accountingSubjectRepository.findByNameContaining(name);
    }
    
    /**
     * 获取科目树形结构
     */
    @Transactional(readOnly = true)
    public List<AccountingSubject> getSubjectTree() {
        return accountingSubjectRepository.findAllOrderByLevelAndSortOrder();
    }
    
    /**
     * 获取所有科目
     */
    @Transactional(readOnly = true)
    public List<AccountingSubject> findAll() {
        return accountingSubjectRepository.findAll();
    }
    
    /**
     * 删除科目
     */
    public void deleteSubject(Long id) {
        AccountingSubject subject = accountingSubjectRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "科目不存在"));
        
        // 检查是否有子科目
        List<AccountingSubject> children = accountingSubjectRepository.findByParentAndStatus(subject, true);
        if (!children.isEmpty()) {
            throw new BusinessException(400, "该科目下还有子科目，无法删除");
        }
        
        // 检查是否已被使用（这里可以添加业务逻辑检查）
        // 例如：检查是否有凭证使用了该科目
        
        accountingSubjectRepository.delete(subject);
        
        // 如果父科目没有其他子科目，将父科目设置为叶子节点
        if (subject.getParent() != null) {
            List<AccountingSubject> siblings = accountingSubjectRepository.findByParentAndStatus(subject.getParent(), true);
            if (siblings.isEmpty()) {
                AccountingSubject parent = subject.getParent();
                parent.setIsLeaf(true);
                accountingSubjectRepository.save(parent);
            }
        }
    }
    
    /**
     * 启用/禁用科目
     */
    public AccountingSubject toggleSubjectStatus(Long id) {
        AccountingSubject subject = accountingSubjectRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "科目不存在"));
        
        subject.setStatus(!subject.getStatus());
        return accountingSubjectRepository.save(subject);
    }
    
    /**
     * 计算科目余额
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateSubjectBalance(Long subjectId) {
        accountingSubjectRepository.findById(subjectId)
                .orElseThrow(() -> new BusinessException(404, "科目不存在"));
        
        // 这里需要调用VoucherDetailService来计算余额
        // 暂时返回0，后续在VoucherDetailService中实现
        return BigDecimal.ZERO;
    }
    
    /**
     * 获取科目余额（包含子科目）
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateSubjectBalanceWithChildren(Long subjectId) {
        AccountingSubject subject = accountingSubjectRepository.findById(subjectId)
                .orElseThrow(() -> new BusinessException(404, "科目不存在"));
        
        BigDecimal balance = calculateSubjectBalance(subjectId);
        
        // 递归计算子科目余额
        List<AccountingSubject> children = accountingSubjectRepository.findByParentAndStatus(subject, true);
        for (AccountingSubject child : children) {
            balance = balance.add(calculateSubjectBalanceWithChildren(child.getId()));
        }
        
        return balance;
    }
}
