package com.example.cursor_cash.csubooks.purchase.controller;

import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.csubooks.purchase.dto.*;
import com.example.cursor_cash.csubooks.purchase.entity.*;
import com.example.cursor_cash.csubooks.purchase.service.PurchaseCsuService;
import com.example.cursor_cash.csubooks.purchase.vo.SupplierVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * CSUBooks 采购管理模块接口
 */
@RestController
@RequestMapping("/purchase")
@RequiredArgsConstructor
@Slf4j
public class PurchaseCsuController {
    
    private final PurchaseCsuService purchaseService;
    
    // ==================== 采购订单接口 ====================
    
    /**
     * 分页查询采购订单
     */
    @GetMapping("/order/fetch")
    public Result<Page<PurchaseOrderEntity>> getOrderPage(
            @RequestParam String bookId,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String supplierId,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) String orderDateStart,
            @RequestParam(required = false) String orderDateEnd,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        PurchaseOrderPageDto dto = new PurchaseOrderPageDto();
        dto.setBookId(bookId);
        dto.setOrderNo(orderNo);
        dto.setSupplierId(supplierId);
        dto.setSupplierName(supplierName);
        if (orderDateStart != null) {
            dto.setOrderDateStart(LocalDate.parse(orderDateStart));
        }
        if (orderDateEnd != null) {
            dto.setOrderDateEnd(LocalDate.parse(orderDateEnd));
        }
        dto.setStatus(status);
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        return Result.success(purchaseService.getOrderPage(dto));
    }
    
    /**
     * 根据ID查询采购订单（包含明细）
     */
    @GetMapping("/order/get/{id}")
    public Result<PurchaseOrderEntity> getOrderById(@PathVariable String id) {
        return Result.success(purchaseService.getOrderById(id));
    }
    
    /**
     * 新增采购订单
     */
    @PostMapping("/order/save")
    public Result<PurchaseOrderEntity> saveOrder(@RequestBody PurchaseOrderChangeDto dto) {
        return Result.success(purchaseService.saveOrder(dto));
    }
    
    /**
     * 更新采购订单
     */
    @PutMapping("/order/update")
    public Result<PurchaseOrderEntity> updateOrder(@RequestBody PurchaseOrderChangeDto dto) {
        return Result.success(purchaseService.updateOrder(dto));
    }
    
    /**
     * 删除采购订单
     */
    @DeleteMapping("/order/delete")
    public Result<String> deleteOrders(@RequestParam List<String> ids) {
        purchaseService.deleteOrders(ids);
        return Result.success("删除成功");
    }
    
    // ==================== 供应商接口 ====================
    
    /**
     * 分页查询供应商
     */
    @GetMapping("/supplier/fetch")
    public Result<Page<SupplierEntity>> getSupplierPage(
            @RequestParam String bookId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String contactPerson,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        SupplierPageDto dto = new SupplierPageDto();
        dto.setBookId(bookId);
        dto.setName(name);
        dto.setCode(code);
        dto.setContactPerson(contactPerson);
        dto.setStatus(status);
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        return Result.success(purchaseService.getSupplierPage(dto));
    }
    
    /**
     * 根据ID查询供应商
     */
    @GetMapping("/supplier/get/{id}")
    public Result<SupplierEntity> getSupplierById(@PathVariable String id) {
        return Result.success(purchaseService.getSupplierById(id));
    }
    
    /**
     * 新增供应商
     */
    @PostMapping("/supplier/save")
    public Result<SupplierEntity> saveSupplier(@RequestBody SupplierChangeDto dto) {
        return Result.success(purchaseService.saveSupplier(dto));
    }
    
    /**
     * 更新供应商
     */
    @PutMapping("/supplier/update")
    public Result<SupplierEntity> updateSupplier(@RequestBody SupplierChangeDto dto) {
        return Result.success(purchaseService.updateSupplier(dto));
    }
    
    /**
     * 删除供应商
     */
    @DeleteMapping("/supplier/delete")
    public Result<String> deleteSuppliers(@RequestParam List<String> ids) {
        purchaseService.deleteSuppliers(ids);
        return Result.success("删除成功");
    }
    
    /**
     * 查询所有启用的供应商（用于下拉选择）
     */
    @GetMapping("/supplier/fetchAll")
    public Result<List<SupplierVo>> getAllEnabledSuppliers(@RequestParam String bookId) {
        return Result.success(purchaseService.getAllEnabledSuppliers(bookId));
    }
}

