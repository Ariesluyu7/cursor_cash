package com.example.cursor_cash.csubooks.cashier.repository;

import com.example.cursor_cash.csubooks.cashier.entity.JournalAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 日记账账户 Repository
 */
@Repository
public interface JournalAccountRepository extends JpaRepository<JournalAccountEntity, String> {
    
    /**
     * 根据账套ID查询所有未删除的账户
     */
    List<JournalAccountEntity> findByBookIdAndDeletedOrderBySortIndexAsc(String bookId, String deleted);
    
    /**
     * 根据账套ID和账户类型查询
     */
    List<JournalAccountEntity> findByBookIdAndCategoryAndDeletedOrderBySortIndexAsc(
            String bookId, JournalAccountEntity.AccountCategory category, String deleted);
    
    /**
     * 更新账户余额（增加收入）
     */
    @Modifying
    @Query("UPDATE JournalAccountEntity j SET j.balance = j.balance + :income WHERE j.id = :accId AND j.deleted = 'n'")
    int addIncome(@Param("accId") String accId, @Param("income") BigDecimal income);
    
    /**
     * 更新账户余额（增加支出）
     */
    @Modifying
    @Query("UPDATE JournalAccountEntity j SET j.balance = j.balance - :expenditure WHERE j.id = :accId AND j.deleted = 'n'")
    int addExpenditure(@Param("accId") String accId, @Param("expenditure") BigDecimal expenditure);
}

