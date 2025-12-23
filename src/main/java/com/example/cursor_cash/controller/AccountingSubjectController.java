package com.example.cursor_cash.controller;

import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.entity.AccountingSubject;
import com.example.cursor_cash.service.AccountingSubjectService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 会计科目管理控制器
 */
@RestController
@RequestMapping("/api/accounting-subjects")
@RequiredArgsConstructor
public class AccountingSubjectController {
    
    private final AccountingSubjectService accountingSubjectService;
    
    /**
     * 创建会计科目
     */
    @PostMapping
    public Result<AccountingSubject> createSubject(@Valid @RequestBody AccountingSubject subject) {
        AccountingSubject createdSubject = accountingSubjectService.createSubject(subject);
        return Result.success("科目创建成功", createdSubject);
    }
    
    /**
     * 更新会计科目
     */
    @PutMapping("/{id}")
    public Result<AccountingSubject> updateSubject(@PathVariable Long id, @Valid @RequestBody AccountingSubject subject) {
        subject.setId(id);
        AccountingSubject updatedSubject = accountingSubjectService.updateSubject(subject);
        return Result.success("科目更新成功", updatedSubject);
    }
    
    /**
     * 根据ID获取科目
     */
    @GetMapping("/{id}")
    public Result<AccountingSubject> getSubjectById(@PathVariable Long id) {
        Optional<AccountingSubject> subject = accountingSubjectService.findById(id);
        if (subject.isPresent()) {
            return Result.success(subject.get());
        } else {
            return Result.notFound("科目不存在");
        }
    }
    
    /**
     * 根据科目编码获取科目
     */
    @GetMapping("/code/{code}")
    public Result<AccountingSubject> getSubjectByCode(@PathVariable String code) {
        Optional<AccountingSubject> subject = accountingSubjectService.findByCode(code);
        if (subject.isPresent()) {
            return Result.success(subject.get());
        } else {
            return Result.notFound("科目不存在");
        }
    }
    
    /**
     * 获取根科目（一级科目）
     */
    @GetMapping("/root")
    public Result<List<AccountingSubject>> getRootSubjects() {
        List<AccountingSubject> subjects = accountingSubjectService.getRootSubjects();
        return Result.success(subjects);
    }
    
    /**
     * 根据父科目获取子科目
     */
    @GetMapping("/{parentId}/children")
    public Result<List<AccountingSubject>> getChildrenSubjects(@PathVariable Long parentId) {
        List<AccountingSubject> subjects = accountingSubjectService.getChildrenSubjects(parentId);
        return Result.success(subjects);
    }
    
    /**
     * 根据科目类别获取科目
     */
    @GetMapping("/category/{category}")
    public Result<List<AccountingSubject>> getSubjectsByCategory(@PathVariable AccountingSubject.SubjectCategory category) {
        List<AccountingSubject> subjects = accountingSubjectService.getSubjectsByCategory(category);
        return Result.success(subjects);
    }
    
    /**
     * 根据科目子类别获取科目
     */
    @GetMapping("/sub-category/{subCategory}")
    public Result<List<AccountingSubject>> getSubjectsBySubCategory(@PathVariable AccountingSubject.SubjectSubCategory subCategory) {
        List<AccountingSubject> subjects = accountingSubjectService.getSubjectsBySubCategory(subCategory);
        return Result.success(subjects);
    }
    
    /**
     * 根据科目级别获取科目
     */
    @GetMapping("/level/{level}")
    public Result<List<AccountingSubject>> getSubjectsByLevel(@PathVariable Integer level) {
        List<AccountingSubject> subjects = accountingSubjectService.getSubjectsByLevel(level);
        return Result.success(subjects);
    }
    
    /**
     * 获取叶子科目（最底层科目）
     */
    @GetMapping("/leaf")
    public Result<List<AccountingSubject>> getLeafSubjects() {
        List<AccountingSubject> subjects = accountingSubjectService.getLeafSubjects();
        return Result.success(subjects);
    }
    
    /**
     * 根据科目名称搜索
     */
    @GetMapping("/search")
    public Result<List<AccountingSubject>> searchSubjectsByName(@RequestParam String name) {
        List<AccountingSubject> subjects = accountingSubjectService.searchByName(name);
        return Result.success(subjects);
    }
    
    /**
     * 获取科目树形结构
     */
    @GetMapping("/tree")
    public Result<List<AccountingSubject>> getSubjectTree() {
        List<AccountingSubject> subjects = accountingSubjectService.getSubjectTree();
        return Result.success(subjects);
    }
    
    /**
     * 获取所有科目
     */
    @GetMapping
    public Result<List<AccountingSubject>> getAllSubjects() {
        List<AccountingSubject> subjects = accountingSubjectService.findAll();
        return Result.success(subjects);
    }
    
    /**
     * 删除科目
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteSubject(@PathVariable Long id) {
        accountingSubjectService.deleteSubject(id);
        return Result.success("科目删除成功");
    }
    
    /**
     * 启用/禁用科目
     */
    @PutMapping("/{id}/toggle-status")
    public Result<AccountingSubject> toggleSubjectStatus(@PathVariable Long id) {
        AccountingSubject subject = accountingSubjectService.toggleSubjectStatus(id);
        return Result.success("科目状态更新成功", subject);
    }
    
    /**
     * 计算科目余额
     */
    @GetMapping("/{id}/balance")
    public Result<Map<String, Object>> getSubjectBalance(@PathVariable Long id) {
        BigDecimal balance = accountingSubjectService.calculateSubjectBalance(id);
        BigDecimal balanceWithChildren = accountingSubjectService.calculateSubjectBalanceWithChildren(id);
        
        Map<String, Object> data = new HashMap<>();
        data.put("subjectId", id);
        data.put("balance", balance);
        data.put("balanceWithChildren", balanceWithChildren);
        
        return Result.success(data);
    }
    
    /**
     * 获取科目统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getSubjectStatistics() {
        List<AccountingSubject> allSubjects = accountingSubjectService.findAll();
        List<AccountingSubject> rootSubjects = accountingSubjectService.getRootSubjects();
        List<AccountingSubject> leafSubjects = accountingSubjectService.getLeafSubjects();
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("total", allSubjects.size());
        statistics.put("root", rootSubjects.size());
        statistics.put("leaf", leafSubjects.size());
        statistics.put("asset", accountingSubjectService.getSubjectsByCategory(AccountingSubject.SubjectCategory.ASSET).size());
        statistics.put("liability", accountingSubjectService.getSubjectsByCategory(AccountingSubject.SubjectCategory.LIABILITY).size());
        statistics.put("equity", accountingSubjectService.getSubjectsByCategory(AccountingSubject.SubjectCategory.EQUITY).size());
        statistics.put("revenue", accountingSubjectService.getSubjectsByCategory(AccountingSubject.SubjectCategory.REVENUE).size());
        statistics.put("expense", accountingSubjectService.getSubjectsByCategory(AccountingSubject.SubjectCategory.EXPENSE).size());
        
        return Result.success(statistics);
    }
}
