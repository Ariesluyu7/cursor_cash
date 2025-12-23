package com.example.cursor_cash.csubooks.sales.service;

import com.example.cursor_cash.common.BusinessException;
import com.example.cursor_cash.csubooks.sales.dto.*;
import com.example.cursor_cash.csubooks.sales.entity.*;
import com.example.cursor_cash.csubooks.sales.repository.*;
import com.example.cursor_cash.csubooks.sales.vo.CustomerVo;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * CSUBooks 销售管理模块服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SalesCsuService {
    
    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final CustomerRepository customerRepository;
    
    // ==================== 发票管理 ====================
    
    /**
     * 分页查询发票
     */
    @Transactional(readOnly = true)
    public Page<InvoiceEntity> getInvoicePage(InvoicePageDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        
        Pageable pageable = PageRequest.of(
                dto.getPageNum() != null && dto.getPageNum() > 0 ? dto.getPageNum() - 1 : 0,
                dto.getPageSize() != null && dto.getPageSize() > 0 ? dto.getPageSize() : 20,
                Sort.by(Sort.Direction.DESC, "invoiceDate", "createdDate"));
        
        Specification<InvoiceEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            
            predicates.getExpressions().add(cb.equal(root.get("bookId"), dto.getBookId()));
            predicates.getExpressions().add(cb.equal(root.get("deleted"), "n"));
            
            if (StringUtils.hasText(dto.getInvoiceNo())) {
                predicates.getExpressions().add(cb.like(root.get("invoiceNo"), "%" + dto.getInvoiceNo() + "%"));
            }
            if (StringUtils.hasText(dto.getCustomerId())) {
                predicates.getExpressions().add(cb.equal(root.get("customerId"), dto.getCustomerId()));
            }
            if (StringUtils.hasText(dto.getCustomerName())) {
                predicates.getExpressions().add(cb.like(root.get("customerName"), "%" + dto.getCustomerName() + "%"));
            }
            if (dto.getInvoiceDateStart() != null && dto.getInvoiceDateEnd() != null) {
                predicates.getExpressions().add(cb.between(root.get("invoiceDate"), dto.getInvoiceDateStart(), dto.getInvoiceDateEnd()));
            }
            
            return predicates;
        };
        
        return invoiceRepository.findAll(spec, pageable);
    }
    
    /**
     * 根据ID查询发票（包含明细）
     */
    @Transactional(readOnly = true)
    public InvoiceEntity getInvoiceById(String id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "发票不存在"));
    }
    
    /**
     * 查询发票明细
     */
    @Transactional(readOnly = true)
    public List<InvoiceItemEntity> getInvoiceItems(String invoiceId) {
        return invoiceItemRepository.findByInvoiceIdAndDeletedOrderByItemNoAsc(invoiceId, "n");
    }
    
    /**
     * 新增发票
     */
    @Transactional
    public InvoiceEntity saveInvoice(InvoiceChangeDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException(400, "发票明细不能为空");
        }
        
        // 计算发票金额
        calculateInvoiceAmount(dto);
        
        // 生成发票编号
        String invoiceNo = generateInvoiceNo(dto.getBookId());
        
        // 保存发票主表
        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setId(UUID.randomUUID().toString().replace("-", ""));
        invoice.setBookId(dto.getBookId());
        invoice.setInvoiceNo(invoiceNo);
        invoice.setCustomerId(dto.getCustomerId());
        invoice.setCustomerName(dto.getCustomerName());
        invoice.setInvoiceDate(dto.getInvoiceDate() != null ? dto.getInvoiceDate() : LocalDate.now());
        invoice.setCurrency(StringUtils.hasText(dto.getCurrency()) ? dto.getCurrency() : "CNY");
        invoice.setRemark(dto.getRemark());
        invoice.setTotalAmount(dto.getTotalAmount());
        invoice.setTaxAmount(dto.getTaxAmount());
        invoice.setAmountWithTax(dto.getAmountWithTax());
        
        invoice = invoiceRepository.save(invoice);
        
        // 保存发票明细
        saveInvoiceItems(invoice.getId(), dto.getItems());
        
        return invoice;
    }
    
    /**
     * 删除发票
     */
    @Transactional
    public void deleteInvoices(List<String> ids) {
        List<InvoiceEntity> invoices = invoiceRepository.findAllById(ids);
        invoices.forEach(invoice -> {
            invoice.setDeleted("y");
            // 同时删除明细
            invoiceItemRepository.deleteByInvoiceId(invoice.getId());
        });
        invoiceRepository.saveAll(invoices);
    }
    
    /**
     * 保存发票明细
     */
    private void saveInvoiceItems(String invoiceId, List<InvoiceItemChangeDto> items) {
        for (InvoiceItemChangeDto itemDto : items) {
            InvoiceItemEntity item = new InvoiceItemEntity();
            item.setId(UUID.randomUUID().toString().replace("-", ""));
            item.setInvoiceId(invoiceId);
            item.setItemNo(itemDto.getItemNo());
            item.setDescription(itemDto.getDescription());
            item.setRevenueSubjectId(itemDto.getRevenueSubjectId());
            item.setRevenueSubjectName(itemDto.getRevenueSubjectName());
            item.setUnitPrice(itemDto.getUnitPrice() != null ? itemDto.getUnitPrice() : BigDecimal.ZERO);
            item.setQuantity(itemDto.getQuantity() != null ? itemDto.getQuantity() : BigDecimal.ZERO);
            item.setAmount(itemDto.getAmount() != null ? itemDto.getAmount() : BigDecimal.ZERO);
            item.setTaxRate(itemDto.getTaxRate() != null ? itemDto.getTaxRate() : BigDecimal.ZERO);
            item.setTaxAmount(itemDto.getTaxAmount() != null ? itemDto.getTaxAmount() : BigDecimal.ZERO);
            item.setAmountWithTax(itemDto.getAmountWithTax() != null ? itemDto.getAmountWithTax() : BigDecimal.ZERO);
            item.setRemark(itemDto.getRemark());
            
            invoiceItemRepository.save(item);
        }
    }
    
    /**
     * 计算发票金额
     */
    private void calculateInvoiceAmount(InvoiceChangeDto dto) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalTaxAmount = BigDecimal.ZERO;
        BigDecimal totalAmountWithTax = BigDecimal.ZERO;
        
        if (dto.getItems() != null) {
            for (InvoiceItemChangeDto item : dto.getItems()) {
                BigDecimal quantity = item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO;
                BigDecimal unitPrice = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;
                BigDecimal taxRate = item.getTaxRate() != null ? item.getTaxRate() : BigDecimal.ZERO;
                
                // 金额 = 数量 * 单价
                BigDecimal amount = quantity.multiply(unitPrice);
                item.setAmount(amount);
                
                // 税额 = 金额 * 税率 / 100
                BigDecimal taxAmount = amount.multiply(taxRate).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
                item.setTaxAmount(taxAmount);
                
                // 含税金额 = 金额 + 税额
                BigDecimal amountWithTax = amount.add(taxAmount);
                item.setAmountWithTax(amountWithTax);
                
                totalAmount = totalAmount.add(amount);
                totalTaxAmount = totalTaxAmount.add(taxAmount);
                totalAmountWithTax = totalAmountWithTax.add(amountWithTax);
            }
        }
        
        dto.setTotalAmount(totalAmount);
        dto.setTaxAmount(totalTaxAmount);
        dto.setAmountWithTax(totalAmountWithTax);
    }
    
    /**
     * 生成发票编号
     */
    private String generateInvoiceNo(String bookId) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "INV" + dateStr + randomStr;
    }
    
    // ==================== 客户管理 ====================
    
    /**
     * 分页查询客户
     */
    @Transactional(readOnly = true)
    public Page<CustomerEntity> getCustomerPage(CustomerPageDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        
        Pageable pageable = PageRequest.of(
                dto.getPageNum() != null && dto.getPageNum() > 0 ? dto.getPageNum() - 1 : 0,
                dto.getPageSize() != null && dto.getPageSize() > 0 ? dto.getPageSize() : 20,
                Sort.by(Sort.Direction.ASC, "name"));
        
        Specification<CustomerEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            
            predicates.getExpressions().add(cb.equal(root.get("bookId"), dto.getBookId()));
            predicates.getExpressions().add(cb.equal(root.get("deleted"), "n"));
            
            if (StringUtils.hasText(dto.getName())) {
                predicates.getExpressions().add(cb.like(root.get("name"), "%" + dto.getName() + "%"));
            }
            if (StringUtils.hasText(dto.getCode())) {
                predicates.getExpressions().add(cb.like(root.get("code"), "%" + dto.getCode() + "%"));
            }
            if (StringUtils.hasText(dto.getContactPerson())) {
                predicates.getExpressions().add(cb.like(root.get("contactPerson"), "%" + dto.getContactPerson() + "%"));
            }
            if (dto.getStatus() != null) {
                predicates.getExpressions().add(cb.equal(root.get("status"), dto.getStatus()));
            }
            
            return predicates;
        };
        
        return customerRepository.findAll(spec, pageable);
    }
    
    /**
     * 根据ID查询客户
     */
    @Transactional(readOnly = true)
    public CustomerEntity getCustomerById(String id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "客户不存在"));
    }
    
    /**
     * 新增客户
     */
    @Transactional
    public CustomerEntity saveCustomer(CustomerChangeDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        if (!StringUtils.hasText(dto.getName())) {
            throw new BusinessException(400, "客户名称不能为空");
        }
        
        // 检查编码是否重复
        if (StringUtils.hasText(dto.getCode())) {
            customerRepository.findByBookIdAndCodeAndDeleted(dto.getBookId(), dto.getCode(), "n")
                    .ifPresent(c -> {
                        throw new BusinessException(400, "客户编码已存在");
                    });
        }
        
        CustomerEntity entity = new CustomerEntity();
        entity.setId(UUID.randomUUID().toString().replace("-", ""));
        entity.setBookId(dto.getBookId());
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setContactPerson(dto.getContactPerson());
        entity.setContactPhone(dto.getContactPhone());
        entity.setContactEmail(dto.getContactEmail());
        entity.setAddress(dto.getAddress());
        entity.setTaxNumber(dto.getTaxNumber());
        entity.setBankName(dto.getBankName());
        entity.setBankAccount(dto.getBankAccount());
        entity.setRemark(dto.getRemark());
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        
        return customerRepository.save(entity);
    }
    
    /**
     * 更新客户
     */
    @Transactional
    public CustomerEntity updateCustomer(CustomerChangeDto dto) {
        if (!StringUtils.hasText(dto.getId())) {
            throw new BusinessException(400, "客户ID不能为空");
        }
        
        CustomerEntity entity = getCustomerById(dto.getId());
        
        // 检查编码是否重复（排除自己）
        if (StringUtils.hasText(dto.getCode()) && !dto.getCode().equals(entity.getCode())) {
            customerRepository.findByBookIdAndCodeAndDeleted(dto.getBookId(), dto.getCode(), "n")
                    .ifPresent(c -> {
                        if (!c.getId().equals(dto.getId())) {
                            throw new BusinessException(400, "客户编码已存在");
                        }
                    });
        }
        
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setContactPerson(dto.getContactPerson());
        entity.setContactPhone(dto.getContactPhone());
        entity.setContactEmail(dto.getContactEmail());
        entity.setAddress(dto.getAddress());
        entity.setTaxNumber(dto.getTaxNumber());
        entity.setBankName(dto.getBankName());
        entity.setBankAccount(dto.getBankAccount());
        entity.setRemark(dto.getRemark());
        entity.setStatus(dto.getStatus());
        
        return customerRepository.save(entity);
    }
    
    /**
     * 删除客户
     */
    @Transactional
    public void deleteCustomers(List<String> ids) {
        List<CustomerEntity> entities = customerRepository.findAllById(ids);
        entities.forEach(entity -> entity.setDeleted("y"));
        customerRepository.saveAll(entities);
    }
    
    /**
     * 查询所有启用的客户（用于下拉选择）
     */
    @Transactional(readOnly = true)
    public List<CustomerVo> getAllEnabledCustomers(String bookId) {
        List<CustomerEntity> customers = customerRepository.findByBookIdAndStatusAndDeletedOrderByNameAsc(bookId, 1, "n");
        return customers.stream()
                .map(c -> {
                    CustomerVo vo = new CustomerVo();
                    vo.setId(c.getId());
                    vo.setName(c.getName());
                    vo.setCode(c.getCode());
                    return vo;
                })
                .collect(Collectors.toList());
    }
}

