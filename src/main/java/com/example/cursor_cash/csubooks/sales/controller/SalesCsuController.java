package com.example.cursor_cash.csubooks.sales.controller;

import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.csubooks.sales.dto.*;
import com.example.cursor_cash.csubooks.sales.entity.*;
import com.example.cursor_cash.csubooks.sales.service.SalesCsuService;
import com.example.cursor_cash.csubooks.sales.vo.CustomerVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * CSUBooks 销售管理模块接口
 */
@RestController
@RequestMapping("/sales")
@RequiredArgsConstructor
@Slf4j
public class SalesCsuController {
    
    private final SalesCsuService salesService;
    
    // ==================== 发票接口 ====================
    
    /**
     * 分页查询发票
     */
    @GetMapping("/invoice/fetch")
    public Result<Page<InvoiceEntity>> getInvoicePage(
            @RequestParam String bookId,
            @RequestParam(required = false) String invoiceNo,
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String invoiceDateStart,
            @RequestParam(required = false) String invoiceDateEnd,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        InvoicePageDto dto = new InvoicePageDto();
        dto.setBookId(bookId);
        dto.setInvoiceNo(invoiceNo);
        dto.setCustomerId(customerId);
        dto.setCustomerName(customerName);
        if (invoiceDateStart != null) {
            dto.setInvoiceDateStart(LocalDate.parse(invoiceDateStart));
        }
        if (invoiceDateEnd != null) {
            dto.setInvoiceDateEnd(LocalDate.parse(invoiceDateEnd));
        }
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        return Result.success(salesService.getInvoicePage(dto));
    }
    
    /**
     * 根据ID查询发票（包含明细）
     */
    @GetMapping("/invoice/get/{id}")
    public Result<InvoiceEntity> getInvoiceById(@PathVariable String id) {
        return Result.success(salesService.getInvoiceById(id));
    }
    
    /**
     * 查询发票明细
     */
    @GetMapping("/invoice/items/{invoiceId}")
    public Result<List<InvoiceItemEntity>> getInvoiceItems(@PathVariable String invoiceId) {
        return Result.success(salesService.getInvoiceItems(invoiceId));
    }
    
    /**
     * 新增发票
     */
    @PostMapping("/invoice/save")
    public Result<InvoiceEntity> saveInvoice(@RequestBody InvoiceChangeDto dto) {
        return Result.success(salesService.saveInvoice(dto));
    }
    
    /**
     * 删除发票
     */
    @DeleteMapping("/invoice/delete")
    public Result<String> deleteInvoices(@RequestParam List<String> ids) {
        salesService.deleteInvoices(ids);
        return Result.success("删除成功");
    }
    
    // ==================== 客户接口 ====================
    
    /**
     * 分页查询客户
     */
    @GetMapping("/customer/fetch")
    public Result<Page<CustomerEntity>> getCustomerPage(
            @RequestParam String bookId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String contactPerson,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        CustomerPageDto dto = new CustomerPageDto();
        dto.setBookId(bookId);
        dto.setName(name);
        dto.setCode(code);
        dto.setContactPerson(contactPerson);
        dto.setStatus(status);
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        return Result.success(salesService.getCustomerPage(dto));
    }
    
    /**
     * 根据ID查询客户
     */
    @GetMapping("/customer/get/{id}")
    public Result<CustomerEntity> getCustomerById(@PathVariable String id) {
        return Result.success(salesService.getCustomerById(id));
    }
    
    /**
     * 新增客户
     */
    @PostMapping("/customer/save")
    public Result<CustomerEntity> saveCustomer(@RequestBody CustomerChangeDto dto) {
        return Result.success(salesService.saveCustomer(dto));
    }
    
    /**
     * 更新客户
     */
    @PutMapping("/customer/update")
    public Result<CustomerEntity> updateCustomer(@RequestBody CustomerChangeDto dto) {
        return Result.success(salesService.updateCustomer(dto));
    }
    
    /**
     * 删除客户
     */
    @DeleteMapping("/customer/delete")
    public Result<String> deleteCustomers(@RequestParam List<String> ids) {
        salesService.deleteCustomers(ids);
        return Result.success("删除成功");
    }
    
    /**
     * 查询所有启用的客户（用于下拉选择）
     */
    @GetMapping("/customer/fetchAll")
    public Result<List<CustomerVo>> getAllEnabledCustomers(@RequestParam String bookId) {
        return Result.success(salesService.getAllEnabledCustomers(bookId));
    }
}

