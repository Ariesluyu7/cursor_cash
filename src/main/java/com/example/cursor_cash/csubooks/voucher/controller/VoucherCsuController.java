package com.example.cursor_cash.csubooks.voucher.controller;

import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.csubooks.voucher.entity.VoucherEntity;
import com.example.cursor_cash.csubooks.voucher.entity.VoucherItemEntity;
import com.example.cursor_cash.csubooks.voucher.service.VoucherCsuService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

/**
 * CSUBooks 凭证接口（对齐 JinBooks 风格的路由）
 */
@RestController
@RequestMapping("/voucher")
@RequiredArgsConstructor
public class VoucherCsuController {

    private final VoucherCsuService voucherService;

    @GetMapping("/fetch")
    public Result<Page<VoucherEntity>> fetch(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam String bookId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Pageable pageable = PageRequest.of(page, size);
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;
        return Result.success(voucherService.fetch(pageable, bookId, start, end));
    }

    @GetMapping("/get/{id}")
    public Result<VoucherEntity> get(@PathVariable String id) {
        return Result.success(voucherService.getById(id));
    }

    @GetMapping("/able-word-num")
    public Result<Integer> ableWordNum(
            @RequestParam String bookId,
            @RequestParam String wordHead,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        return Result.success(voucherService.getAbleWordNum(bookId, wordHead, year, month));
    }

    @PostMapping("/add")
    public Result<VoucherEntity> add(@Valid @RequestBody VoucherRequest req) {
        return Result.success(voucherService.create(req.getVoucher(), req.getItems()));
    }

    @PutMapping("/update")
    public Result<VoucherEntity> update(@Valid @RequestBody VoucherRequest req) {
        return Result.success(voucherService.update(req.getVoucher(), req.getItems()));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable String id) {
        voucherService.delete(id);
        return Result.success(null);
    }

    @Data
    public static class VoucherRequest {
        private VoucherEntity voucher;
        private List<VoucherItemEntity> items;
    }
}



