package com.example.cursor_cash.repository;

import com.example.cursor_cash.entity.AccountingSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 会计科目Repository
 */
@Repository
public interface AccountingSubjectRepository extends JpaRepository<AccountingSubject, Long> {
    
    /**
     * 根据科目编码查找科目
     */
    Optional<AccountingSubject> findByCode(String code);
    
    /**
     * 根据科目编码和状态查找科目
     */
    Optional<AccountingSubject> findByCodeAndStatus(String code, Boolean status);
    
    /**
     * 根据父科目查找子科目
     */
    List<AccountingSubject> findByParentAndStatus(AccountingSubject parent, Boolean status);
    
    /**
     * 查找根科目（一级科目）
     */
    List<AccountingSubject> findByParentIsNullAndStatusOrderBySortOrder(Boolean status);
    
    /**
     * 根据科目类别查找科目
     */
    List<AccountingSubject> findByCategoryAndStatusOrderBySortOrder(AccountingSubject.SubjectCategory category, Boolean status);
    
    /**
     * 根据科目子类别查找科目
     */
    List<AccountingSubject> findBySubCategoryAndStatusOrderBySortOrder(AccountingSubject.SubjectSubCategory subCategory, Boolean status);
    
    /**
     * 根据科目级别查找科目
     */
    List<AccountingSubject> findByLevelAndStatusOrderBySortOrder(Integer level, Boolean status);
    
    /**
     * 根据科目名称模糊查询
     */
    @Query("SELECT s FROM AccountingSubject s WHERE s.name LIKE %:name% AND s.status = true ORDER BY s.sortOrder")
    List<AccountingSubject> findByNameContaining(@Param("name") String name);
    
    /**
     * 检查科目编码是否存在
     */
    boolean existsByCode(String code);
    
    /**
     * 查找叶子科目（最底层科目）
     */
    List<AccountingSubject> findByIsLeafAndStatusOrderBySortOrder(Boolean isLeaf, Boolean status);
    
    /**
     * 根据余额方向查找科目
     */
    List<AccountingSubject> findByBalanceDirectionAndStatusOrderBySortOrder(AccountingSubject.BalanceDirection balanceDirection, Boolean status);
    
    /**
     * 获取科目树形结构
     */
    @Query("SELECT s FROM AccountingSubject s WHERE s.status = true ORDER BY s.level, s.sortOrder")
    List<AccountingSubject> findAllOrderByLevelAndSortOrder();
}

