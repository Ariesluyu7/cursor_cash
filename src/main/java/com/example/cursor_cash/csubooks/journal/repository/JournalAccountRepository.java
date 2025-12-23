package com.example.cursor_cash.csubooks.journal.repository;

import com.example.cursor_cash.csubooks.journal.entity.JournalAccountEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 账户 Repository
 */
@Repository
public interface JournalAccountRepository extends JpaRepository<JournalAccountEntity, String> {
    
    /**
     * 根据账套ID查询所有账户
     */
    List<JournalAccountEntity> findByBookIdAndDeletedOrderBySortIndexAsc(String bookId, String deleted);
    
    /**
     * 根据账套ID分页查询
     */
    Page<JournalAccountEntity> findByBookIdAndDeleted(String bookId, String deleted, Pageable pageable);
    
    /**
     * 根据账套ID和账户类型查询
     */
    List<JournalAccountEntity> findByBookIdAndCategoryAndDeleted(String bookId, String category, String deleted);
    
    /**
     * 收入：增加账户余额
     */
    @Modifying
    @Query("UPDATE JournalAccountEntity SET balance = balance + :income WHERE id = :accId")
    int income(@Param("accId") String accId, @Param("income") BigDecimal income);
    
    /**
     * 支出：减少账户余额
     */
    @Modifying
    @Query("UPDATE JournalAccountEntity SET balance = balance - :expenditure WHERE id = :accId")
    int expenditure(@Param("accId") String accId, @Param("expenditure") BigDecimal expenditure);
    
    /**
     * 结账：本期期初余额=余额
     */
    @Modifying
    @Query("UPDATE JournalAccountEntity SET openingBalance = balance WHERE bookId = :bookId")
    int checkout(@Param("bookId") String bookId);
    
    /**
     * 根据ID查询（排除已删除）
     */
    Optional<JournalAccountEntity> findByIdAndDeleted(String id, String deleted);
    
    /**
     * 计算所有账户余额总和
     */
    @Query("SELECT COALESCE(SUM(balance), 0) FROM JournalAccountEntity WHERE bookId = :bookId AND deleted = 'n'")
    BigDecimal sumBalanceByBookId(@Param("bookId") String bookId);
}



