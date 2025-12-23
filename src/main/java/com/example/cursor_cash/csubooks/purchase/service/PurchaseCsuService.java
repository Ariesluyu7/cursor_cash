package com.example.cursor_cash.csubooks.purchase.service;

import com.example.cursor_cash.common.BusinessException;
import com.example.cursor_cash.csubooks.purchase.dto.*;
import com.example.cursor_cash.csubooks.purchase.entity.*;
import com.example.cursor_cash.csubooks.purchase.repository.*;
import com.example.cursor_cash.csubooks.purchase.vo.SupplierVo;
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
 * CSUBooks 采购管理模块服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PurchaseCsuService {
    
    private final PurchaseOrderRepository orderRepository;
    private final PurchaseOrderItemRepository orderItemRepository;
    private final SupplierRepository supplierRepository;
    
    // ==================== 采购订单管理 ====================
    
    /**
     * 分页查询采购订单
     */
    @Transactional(readOnly = true)
    public Page<PurchaseOrderEntity> getOrderPage(PurchaseOrderPageDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        
        Pageable pageable = PageRequest.of(
                dto.getPageNum() != null && dto.getPageNum() > 0 ? dto.getPageNum() - 1 : 0,
                dto.getPageSize() != null && dto.getPageSize() > 0 ? dto.getPageSize() : 20,
                Sort.by(Sort.Direction.DESC, "orderDate", "createdDate"));
        
        Specification<PurchaseOrderEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            
            predicates.getExpressions().add(cb.equal(root.get("bookId"), dto.getBookId()));
            predicates.getExpressions().add(cb.equal(root.get("deleted"), "n"));
            
            if (StringUtils.hasText(dto.getOrderNo())) {
                predicates.getExpressions().add(cb.like(root.get("orderNo"), "%" + dto.getOrderNo() + "%"));
            }
            if (StringUtils.hasText(dto.getSupplierId())) {
                predicates.getExpressions().add(cb.equal(root.get("supplierId"), dto.getSupplierId()));
            }
            if (StringUtils.hasText(dto.getSupplierName())) {
                predicates.getExpressions().add(cb.like(root.get("supplierName"), "%" + dto.getSupplierName() + "%"));
            }
            if (dto.getOrderDateStart() != null && dto.getOrderDateEnd() != null) {
                predicates.getExpressions().add(cb.between(root.get("orderDate"), dto.getOrderDateStart(), dto.getOrderDateEnd()));
            }
            if (dto.getStatus() != null) {
                predicates.getExpressions().add(cb.equal(root.get("status"), dto.getStatus()));
            }
            
            return predicates;
        };
        
        return orderRepository.findAll(spec, pageable);
    }
    
    /**
     * 根据ID查询采购订单（包含明细）
     */
    @Transactional(readOnly = true)
    public PurchaseOrderEntity getOrderById(String id) {
        PurchaseOrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "采购订单不存在"));
        
        List<PurchaseOrderItemEntity> items = orderItemRepository.findByOrderIdAndDeletedOrderByItemNoAsc(id, "n");
        // 注意：这里不能直接设置items，因为实体类中没有这个字段
        // 如果需要返回明细，可以在VO中处理
        
        return order;
    }
    
    /**
     * 新增采购订单
     */
    @Transactional
    public PurchaseOrderEntity saveOrder(PurchaseOrderChangeDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException(400, "订单明细不能为空");
        }
        
        // 计算订单金额
        calculateOrderAmount(dto);
        
        // 生成订单编号
        String orderNo = generateOrderNo(dto.getBookId());
        
        // 保存订单主表
        PurchaseOrderEntity order = new PurchaseOrderEntity();
        order.setId(UUID.randomUUID().toString().replace("-", ""));
        order.setBookId(dto.getBookId());
        order.setOrderNo(orderNo);
        order.setSupplierId(dto.getSupplierId());
        order.setSupplierName(dto.getSupplierName());
        order.setOrderDate(dto.getOrderDate() != null ? dto.getOrderDate() : LocalDate.now());
        order.setExpectedDate(dto.getExpectedDate());
        order.setCurrency(StringUtils.hasText(dto.getCurrency()) ? dto.getCurrency() : "CNY");
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setPaymentTerm(dto.getPaymentTerm());
        order.setDeliveryAddress(dto.getDeliveryAddress());
        order.setRemark(dto.getRemark());
        order.setStatus(dto.getStatus() != null ? dto.getStatus() : 0);
        order.setTotalAmount(dto.getTotalAmount());
        order.setTaxAmount(dto.getTaxAmount());
        order.setAmountWithTax(dto.getAmountWithTax());
        
        order = orderRepository.save(order);
        
        // 保存订单明细
        saveOrderItems(order.getId(), dto.getItems());
        
        return order;
    }
    
    /**
     * 更新采购订单
     */
    @Transactional
    public PurchaseOrderEntity updateOrder(PurchaseOrderChangeDto dto) {
        if (!StringUtils.hasText(dto.getId())) {
            throw new BusinessException(400, "订单ID不能为空");
        }
        
        PurchaseOrderEntity order = orderRepository.findById(dto.getId())
                .orElseThrow(() -> new BusinessException(404, "采购订单不存在"));
        
        // 计算订单金额
        calculateOrderAmount(dto);
        
        // 更新订单主表
        order.setSupplierId(dto.getSupplierId());
        order.setSupplierName(dto.getSupplierName());
        order.setOrderDate(dto.getOrderDate());
        order.setExpectedDate(dto.getExpectedDate());
        order.setCurrency(StringUtils.hasText(dto.getCurrency()) ? dto.getCurrency() : "CNY");
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setPaymentTerm(dto.getPaymentTerm());
        order.setDeliveryAddress(dto.getDeliveryAddress());
        order.setRemark(dto.getRemark());
        order.setStatus(dto.getStatus());
        order.setTotalAmount(dto.getTotalAmount());
        order.setTaxAmount(dto.getTaxAmount());
        order.setAmountWithTax(dto.getAmountWithTax());
        
        order = orderRepository.save(order);
        
        // 删除原有明细
        orderItemRepository.deleteByOrderId(dto.getId());
        
        // 保存新的明细
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            saveOrderItems(order.getId(), dto.getItems());
        }
        
        return order;
    }
    
    /**
     * 删除采购订单
     */
    @Transactional
    public void deleteOrders(List<String> ids) {
        List<PurchaseOrderEntity> orders = orderRepository.findAllById(ids);
        orders.forEach(order -> {
            order.setDeleted("y");
            // 同时删除明细
            orderItemRepository.deleteByOrderId(order.getId());
        });
        orderRepository.saveAll(orders);
    }
    
    /**
     * 保存订单明细
     */
    private void saveOrderItems(String orderId, List<PurchaseOrderItemChangeDto> items) {
        for (PurchaseOrderItemChangeDto itemDto : items) {
            PurchaseOrderItemEntity item = new PurchaseOrderItemEntity();
            item.setId(UUID.randomUUID().toString().replace("-", ""));
            item.setOrderId(orderId);
            item.setItemNo(itemDto.getItemNo());
            item.setProductName(itemDto.getProductName());
            item.setProductCode(itemDto.getProductCode());
            item.setSpecification(itemDto.getSpecification());
            item.setUnit(itemDto.getUnit());
            item.setQuantity(itemDto.getQuantity() != null ? itemDto.getQuantity() : BigDecimal.ZERO);
            item.setUnitPrice(itemDto.getUnitPrice() != null ? itemDto.getUnitPrice() : BigDecimal.ZERO);
            item.setAmount(itemDto.getAmount() != null ? itemDto.getAmount() : BigDecimal.ZERO);
            item.setTaxRate(itemDto.getTaxRate() != null ? itemDto.getTaxRate() : BigDecimal.ZERO);
            item.setTaxAmount(itemDto.getTaxAmount() != null ? itemDto.getTaxAmount() : BigDecimal.ZERO);
            item.setAmountWithTax(itemDto.getAmountWithTax() != null ? itemDto.getAmountWithTax() : BigDecimal.ZERO);
            item.setRemark(itemDto.getRemark());
            
            orderItemRepository.save(item);
        }
    }
    
    /**
     * 计算订单金额
     */
    private void calculateOrderAmount(PurchaseOrderChangeDto dto) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalTaxAmount = BigDecimal.ZERO;
        BigDecimal totalAmountWithTax = BigDecimal.ZERO;
        
        if (dto.getItems() != null) {
            for (PurchaseOrderItemChangeDto item : dto.getItems()) {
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
     * 生成订单编号
     */
    private String generateOrderNo(String bookId) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "PO" + dateStr + randomStr;
    }
    
    // ==================== 供应商管理 ====================
    
    /**
     * 分页查询供应商
     */
    @Transactional(readOnly = true)
    public Page<SupplierEntity> getSupplierPage(SupplierPageDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        
        Pageable pageable = PageRequest.of(
                dto.getPageNum() != null && dto.getPageNum() > 0 ? dto.getPageNum() - 1 : 0,
                dto.getPageSize() != null && dto.getPageSize() > 0 ? dto.getPageSize() : 20,
                Sort.by(Sort.Direction.ASC, "name"));
        
        Specification<SupplierEntity> spec = (root, query, cb) -> {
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
        
        return supplierRepository.findAll(spec, pageable);
    }
    
    /**
     * 根据ID查询供应商
     */
    @Transactional(readOnly = true)
    public SupplierEntity getSupplierById(String id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "供应商不存在"));
    }
    
    /**
     * 新增供应商
     */
    @Transactional
    public SupplierEntity saveSupplier(SupplierChangeDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        if (!StringUtils.hasText(dto.getName())) {
            throw new BusinessException(400, "供应商名称不能为空");
        }
        
        // 检查编码是否重复
        if (StringUtils.hasText(dto.getCode())) {
            supplierRepository.findByBookIdAndCodeAndDeleted(dto.getBookId(), dto.getCode(), "n")
                    .ifPresent(s -> {
                        throw new BusinessException(400, "供应商编码已存在");
                    });
        }
        
        SupplierEntity entity = new SupplierEntity();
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
        
        return supplierRepository.save(entity);
    }
    
    /**
     * 更新供应商
     */
    @Transactional
    public SupplierEntity updateSupplier(SupplierChangeDto dto) {
        if (!StringUtils.hasText(dto.getId())) {
            throw new BusinessException(400, "供应商ID不能为空");
        }
        
        SupplierEntity entity = getSupplierById(dto.getId());
        
        // 检查编码是否重复（排除自己）
        if (StringUtils.hasText(dto.getCode()) && !dto.getCode().equals(entity.getCode())) {
            supplierRepository.findByBookIdAndCodeAndDeleted(dto.getBookId(), dto.getCode(), "n")
                    .ifPresent(s -> {
                        if (!s.getId().equals(dto.getId())) {
                            throw new BusinessException(400, "供应商编码已存在");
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
        
        return supplierRepository.save(entity);
    }
    
    /**
     * 删除供应商
     */
    @Transactional
    public void deleteSuppliers(List<String> ids) {
        List<SupplierEntity> entities = supplierRepository.findAllById(ids);
        entities.forEach(entity -> entity.setDeleted("y"));
        supplierRepository.saveAll(entities);
    }
    
    /**
     * 查询所有启用的供应商（用于下拉选择）
     */
    @Transactional(readOnly = true)
    public List<SupplierVo> getAllEnabledSuppliers(String bookId) {
        List<SupplierEntity> suppliers = supplierRepository.findByBookIdAndStatusAndDeletedOrderByNameAsc(bookId, 1, "n");
        return suppliers.stream()
                .map(s -> {
                    SupplierVo vo = new SupplierVo();
                    vo.setId(s.getId());
                    vo.setName(s.getName());
                    vo.setCode(s.getCode());
                    return vo;
                })
                .collect(Collectors.toList());
    }
}

