package com.example.cursor_cash.csubooks.journal.controller;

import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.csubooks.journal.entity.JournalAccountEntity;
import com.example.cursor_cash.csubooks.journal.service.JournalAccountCsuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 账户管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/journal/account")
@RequiredArgsConstructor
public class JournalAccountCsuController {
    
    private final JournalAccountCsuService journalAccountCsuService;
    
    /**
     * 分页查询账户
     */
    @GetMapping("/fetch")
    public Result<Page<JournalAccountEntity>> fetch(
            @RequestParam String bookId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "sortIndex") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return journalAccountCsuService.fetch(bookId, pageable);
    }
    
    /**
     * 查询所有账户
     */
    @GetMapping("/findAll")
    public Result<List<JournalAccountEntity>> findAll(@RequestParam String bookId) {
        return journalAccountCsuService.findAll(bookId);
    }
    
    /**
     * 所有账户余额汇总
     */
    @GetMapping("/allBalance")
    public Result<BigDecimal> allBalance(@RequestParam String bookId) {
        return journalAccountCsuService.allBalance(bookId);
    }
    
    /**
     * 根据ID查询账户
     */
    @GetMapping("/get/{id}")
    public Result<JournalAccountEntity> getById(@PathVariable String id) {
        return journalAccountCsuService.getById(id);
    }
    
    /**
     * 新增账户
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody JournalAccountEntity account, 
                              @RequestParam String bookId,
                              Authentication authentication) {
        String userId = authentication.getName(); // 简化，实际应该从 User 对象获取
        return journalAccountCsuService.add(account, bookId, userId);
    }
    
    /**
     * 更新账户
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody JournalAccountEntity account, Authentication authentication) {
        String userId = authentication.getName();
        return journalAccountCsuService.update(account, userId);
    }
    
    /**
     * 删除账户
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable String id) {
        return journalAccountCsuService.delete(id);
    }
    
    /**
     * 根据账户类型查询
     */
    @GetMapping("/category")
    public Result<List<JournalAccountEntity>> findByCategory(
            @RequestParam String bookId,
            @RequestParam String category) {
        return journalAccountCsuService.findByCategory(bookId, category);
    }
}



