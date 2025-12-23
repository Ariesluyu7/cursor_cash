package com.example.cursor_cash.csubooks.voucher.service;

import com.example.cursor_cash.csubooks.voucher.entity.VoucherEntity;
import com.example.cursor_cash.csubooks.voucher.entity.VoucherItemEntity;
import com.example.cursor_cash.csubooks.voucher.repository.VoucherItemRepository;
import com.example.cursor_cash.csubooks.voucher.repository.VoucherRepository;
import com.example.cursor_cash.common.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

/**
 * CSUBooks 凭证模块服务（简化版，基于 JinBooks 逻辑）
 */
@Service
@RequiredArgsConstructor
public class VoucherCsuService {

    private final VoucherRepository voucherRepository;
    private final VoucherItemRepository voucherItemRepository;

    @Transactional(readOnly = true)
    public Page<VoucherEntity> fetch(Pageable pageable, String bookId, LocalDate start, LocalDate end) {
        Specification<VoucherEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (bookId != null) {
                predicates.getExpressions().add(cb.equal(root.get("bookId"), bookId));
            }
            if (start != null && end != null) {
                predicates.getExpressions().add(cb.between(root.get("voucherDate"), start, end));
            }
            return predicates;
        };
        return voucherRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public VoucherEntity getById(String id) {
        return voucherRepository.findById(id).orElseThrow(() -> new BusinessException(404, "凭证不存在"));
    }

    @Transactional
    public VoucherEntity create(VoucherEntity voucher, List<VoucherItemEntity> items) {
        if (voucher.getId() == null) {
            voucher.setId(UUID.randomUUID().toString());
        }
        computeTotals(voucher, items);
        voucherRepository.save(voucher);
        persistItems(voucher.getId(), items, voucher.getBookId(), voucher.getVoucherDate());
        return voucher;
    }

    @Transactional
    public VoucherEntity update(VoucherEntity voucher, List<VoucherItemEntity> items) {
        VoucherEntity existing = getById(voucher.getId());
        voucher.setStatus(existing.getStatus());
        computeTotals(voucher, items);
        voucherRepository.save(voucher);
        voucherItemRepository.deleteByVoucherId(voucher.getId());
        persistItems(voucher.getId(), items, voucher.getBookId(), voucher.getVoucherDate());
        return voucher;
    }

    @Transactional
    public void delete(String id) {
        VoucherEntity existing = getById(id);
        if (!"draft".equalsIgnoreCase(existing.getStatus())) {
            throw new BusinessException(400, "仅 draft 状态可删除");
        }
        voucherItemRepository.deleteByVoucherId(id);
        voucherRepository.delete(existing);
    }

    /**
     * 生成可用字号（简化：按月累加）
     */
    @Transactional(readOnly = true)
    public int getAbleWordNum(String bookId, String wordHead, Integer year, Integer month) {
        YearMonth ym = (year != null && month != null) ? YearMonth.of(year, month) : YearMonth.now();
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        Specification<VoucherEntity> spec = (root, query, cb) -> cb.and(
                cb.equal(root.get("bookId"), bookId),
                cb.equal(root.get("wordHead"), wordHead),
                cb.between(root.get("voucherDate"), start, end)
        );
        long count = voucherRepository.count(spec);
        return (int) count + 1;
    }

    private void computeTotals(VoucherEntity voucher, List<VoucherItemEntity> items) {
        BigDecimal debit = BigDecimal.ZERO;
        BigDecimal credit = BigDecimal.ZERO;
        for (VoucherItemEntity item : items) {
            if (item.getDebitAmount() != null) {
                debit = debit.add(item.getDebitAmount());
            }
            if (item.getCreditAmount() != null) {
                credit = credit.add(item.getCreditAmount());
            }
        }
        if (debit.compareTo(credit) != 0) {
            throw new BusinessException(400, "借贷不平衡");
        }
        voucher.setDebitAmount(debit);
        voucher.setCreditAmount(credit);
    }

    private void persistItems(String voucherId, List<VoucherItemEntity> items, String bookId, LocalDate date) {
        for (VoucherItemEntity item : items) {
            if (item.getId() == null) {
                item.setId(UUID.randomUUID().toString());
            }
            item.setVoucherId(voucherId);
            item.setBookId(bookId);
            if (item.getVoucherDate() == null) {
                item.setVoucherDate(date);
            }
            voucherItemRepository.save(item);
        }
    }
}

