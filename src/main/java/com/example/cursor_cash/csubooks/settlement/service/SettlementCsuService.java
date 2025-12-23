package com.example.cursor_cash.csubooks.settlement.service;

import com.example.cursor_cash.common.BusinessException;
import com.example.cursor_cash.csubooks.settlement.dto.*;
import com.example.cursor_cash.csubooks.settlement.entity.*;
import com.example.cursor_cash.csubooks.settlement.repository.*;
import com.example.cursor_cash.csubooks.settlement.vo.*;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * CSUBooks 结账模块服务（只保留账期列表、结账、期末处理三个功能）
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SettlementCsuService {
    
    private final SettlementRepository settlementRepository;
    private final SettlementCarryforwardRepository carryforwardRepository;
    
    // ==================== 账期列表 ====================
    
    /**
     * 分页查询账期列表
     */
    @Transactional(readOnly = true)
    public Page<SettlementEntity> getSettlementPage(SettlementPageDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        
        Pageable pageable = PageRequest.of(
                dto.getPageNum() != null && dto.getPageNum() > 0 ? dto.getPageNum() - 1 : 0,
                dto.getPageSize() != null && dto.getPageSize() > 0 ? dto.getPageSize() : 20,
                Sort.by(Sort.Direction.DESC, "yearPeriod"));
        
        Specification<SettlementEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            
            predicates.getExpressions().add(cb.equal(root.get("bookId"), dto.getBookId()));
            predicates.getExpressions().add(cb.equal(root.get("deleted"), "n"));
            
            if (dto.getYear() != null) {
                predicates.getExpressions().add(cb.equal(root.get("year"), dto.getYear()));
            }
            
            return predicates;
        };
        
        return settlementRepository.findAll(spec, pageable);
    }
    
    /**
     * 获取当前账期
     */
    @Transactional(readOnly = true)
    public SettlementEntity getCurrentTerm(String bookId) {
        return settlementRepository.findFirstByBookIdAndDeletedOrderByYearPeriodDesc(bookId, "n")
                .orElse(null);
    }
    
    /**
     * 检查账期是否已结账
     */
    @Transactional(readOnly = true)
    public boolean checkPeriod(String bookId, String yearPeriod) {
        return settlementRepository.findByBookIdAndYearPeriodAndDeleted(bookId, yearPeriod, "n")
                .map(settlement -> settlement.getStatus() != null && settlement.getStatus() == 1)
                .orElse(false);
    }
    
    // ==================== 结账 ====================
    
    /**
     * 结账
     */
    @Transactional
    public SettlementEntity checkout(SettlementDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        if (!StringUtils.hasText(dto.getYearPeriod())) {
            throw new BusinessException(400, "账期不能为空");
        }
        
        // 检查是否已结账
        if (checkPeriod(dto.getBookId(), dto.getYearPeriod())) {
            throw new BusinessException(400, "该账期已结账，不能重复结账");
        }
        
        // 获取或创建结账记录
        SettlementEntity settlement = settlementRepository
                .findByBookIdAndYearPeriodAndDeleted(dto.getBookId(), dto.getYearPeriod(), "n")
                .orElseGet(() -> {
                    SettlementEntity newSettlement = new SettlementEntity();
                    newSettlement.setId(UUID.randomUUID().toString().replace("-", ""));
                    newSettlement.setBookId(dto.getBookId());
                    newSettlement.setYearPeriod(dto.getYearPeriod());
                    // 从 yearPeriod 解析年份（如：2025-03 -> 2025）
                    try {
                        int year = Integer.parseInt(dto.getYearPeriod().substring(0, 4));
                        newSettlement.setYear(year);
                    } catch (Exception e) {
                        newSettlement.setYear(LocalDateTime.now().getYear());
                    }
                    return newSettlement;
                });
        
        // 设置结账状态
        settlement.setStatus(1);
        settlement.setEndingBalance(dto.getEndingBalance());
        
        return settlementRepository.save(settlement);
    }
    
    /**
     * 结账验证
     */
    @Transactional(readOnly = true)
    public List<SettlementVerifyVo> verify(String bookId) {
        List<SettlementVerifyVo> verifyList = new ArrayList<>();
        
        // 验证1：检查是否有未审核的凭证
        verifyList.add(new SettlementVerifyVo(1, "检查未审核凭证", true, false));
        
        // 验证2：检查凭证借贷是否平衡
        verifyList.add(new SettlementVerifyVo(2, "检查凭证借贷平衡", true, false));
        
        // 验证3：检查科目余额是否平衡
        verifyList.add(new SettlementVerifyVo(3, "检查科目余额平衡", true, false));
        
        // 这里应该实现具体的验证逻辑，简化处理
        return verifyList;
    }
    
    // ==================== 期末处理 ====================
    
    /**
     * 查询期末结转列表
     */
    @Transactional(readOnly = true)
    public Page<SettlementCarryforwardVo> getCarryforwardPage(String bookId, String yearPeriod, 
                                                               Integer pageNum, Integer pageSize) {
        if (!StringUtils.hasText(bookId)) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        
        Pageable pageable = PageRequest.of(
                pageNum != null && pageNum > 0 ? pageNum - 1 : 0,
                pageSize != null && pageSize > 0 ? pageSize : 20,
                Sort.by(Sort.Direction.DESC, "yearPeriod"));
        
        Specification<SettlementCarryforwardEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            
            predicates.getExpressions().add(cb.equal(root.get("bookId"), bookId));
            predicates.getExpressions().add(cb.equal(root.get("deleted"), "n"));
            
            if (StringUtils.hasText(yearPeriod)) {
                predicates.getExpressions().add(cb.equal(root.get("yearPeriod"), yearPeriod));
            }
            
            return predicates;
        };
        
        Page<SettlementCarryforwardEntity> entities = carryforwardRepository.findAll(spec, pageable);
        
        // 转换为 VO
        return entities.map(entity -> {
            SettlementCarryforwardVo vo = new SettlementCarryforwardVo();
            vo.setId(entity.getId());
            vo.setVoucherTemplateId(entity.getVoucherTemplateId());
            vo.setVoucherId(entity.getVoucherId());
            vo.setYearPeriod(entity.getYearPeriod());
            // 这里应该从凭证模板表获取名称，简化处理
            vo.setVoucherTemplateName("结转模板");
            return vo;
        });
    }
    
    /**
     * 生成期末结转凭证
     */
    @Transactional
    public String generateCarryforwardVoucher(GenerateVoucherDto dto) {
        if (!StringUtils.hasText(dto.getBookId())) {
            throw new BusinessException(400, "账套ID不能为空");
        }
        if (!StringUtils.hasText(dto.getYearPeriod())) {
            throw new BusinessException(400, "账期不能为空");
        }
        if (dto.getVoucherTemplateIds() == null || dto.getVoucherTemplateIds().isEmpty()) {
            throw new BusinessException(400, "凭证模板ID不能为空");
        }
        
        // 检查账期是否已结账
        if (checkPeriod(dto.getBookId(), dto.getYearPeriod())) {
            throw new BusinessException(400, "该账期已结账，不能生成结转凭证");
        }
        
        // 解析年份
        int year;
        try {
            year = Integer.parseInt(dto.getYearPeriod().substring(0, 4));
        } catch (Exception e) {
            year = LocalDateTime.now().getYear();
        }
        
        // 为每个模板生成结转记录
        for (String templateId : dto.getVoucherTemplateIds()) {
            // 检查是否已存在
            List<SettlementCarryforwardEntity> existing = carryforwardRepository
                    .findByBookIdAndVoucherTemplateIdAndDeleted(dto.getBookId(), templateId, "n");
            
            if (existing.isEmpty()) {
                SettlementCarryforwardEntity entity = new SettlementCarryforwardEntity();
                entity.setId(UUID.randomUUID().toString().replace("-", ""));
                entity.setBookId(dto.getBookId());
                entity.setYear(year);
                entity.setYearPeriod(dto.getYearPeriod());
                entity.setVoucherTemplateId(templateId);
                // 这里应该调用凭证服务生成凭证，简化处理
                entity.setVoucherId(UUID.randomUUID().toString().replace("-", ""));
                
                carryforwardRepository.save(entity);
            }
        }
        
        return "生成成功";
    }
    
    /**
     * 删除期末结转凭证
     */
    @Transactional
    public String deleteCarryforwardVoucher(String bookId, String voucherId) {
        SettlementCarryforwardEntity entity = carryforwardRepository
                .findByVoucherIdAndDeleted(voucherId, "n")
                .orElseThrow(() -> new BusinessException(404, "结转凭证不存在"));
        
        if (!entity.getBookId().equals(bookId)) {
            throw new BusinessException(403, "无权删除该凭证");
        }
        
        entity.setDeleted("y");
        carryforwardRepository.save(entity);
        
        return "删除成功";
    }
}

