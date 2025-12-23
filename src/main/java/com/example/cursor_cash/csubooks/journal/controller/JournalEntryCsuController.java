package com.example.cursor_cash.csubooks.journal.controller;

import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.csubooks.journal.entity.JournalEntryEntity;
import com.example.cursor_cash.csubooks.journal.service.JournalEntryCsuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 日记账管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/journal/entry")
@RequiredArgsConstructor
public class JournalEntryCsuController {
    
    private final JournalEntryCsuService journalEntryCsuService;
    
    /**
     * 分页查询日记账
     */
    @GetMapping("/fetch")
    public Result<Page<JournalEntryEntity>> fetch(
            @RequestParam String bookId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) String accId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "tradeDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return journalEntryCsuService.fetch(bookId, startDate, endDate, accId, pageable);
    }
    
    /**
     * 根据ID查询日记账
     */
    @GetMapping("/get/{id}")
    public Result<JournalEntryEntity> getById(@PathVariable String id) {
        return journalEntryCsuService.getById(id);
    }
    
    /**
     * 新增日记账
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody JournalEntryEntity entry,
                              @RequestParam String bookId,
                              Authentication authentication) {
        String userId = authentication.getName();
        return journalEntryCsuService.add(entry, bookId, userId);
    }
    
    /**
     * 更新日记账
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody JournalEntryEntity entry, Authentication authentication) {
        String userId = authentication.getName();
        return journalEntryCsuService.update(entry, userId);
    }
    
    /**
     * 删除日记账
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable String id) {
        return journalEntryCsuService.delete(id);
    }
    
    /**
     * 根据账户ID查询日记账
     */
    @GetMapping("/acc/{accId}")
    public Result<List<JournalEntryEntity>> findByAccId(@PathVariable String accId) {
        return journalEntryCsuService.findByAccId(accId);
    }
    
    /**
     * 根据凭证ID查询日记账
     */
    @GetMapping("/voucher/{voucherId}")
    public Result<List<JournalEntryEntity>> findByVoucherId(@PathVariable String voucherId) {
        return journalEntryCsuService.findByVoucherId(voucherId);
    }
}



