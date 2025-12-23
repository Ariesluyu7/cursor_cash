package com.example.cursor_cash.repository;

import com.example.cursor_cash.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 供应商Repository
 */
@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    
    /**
     * 根据供应商编码查找供应商
     */
    Optional<Supplier> findByCode(String code);
    
    /**
     * 根据供应商编码和状态查找供应商
     */
    Optional<Supplier> findByCodeAndStatus(String code, Supplier.SupplierStatus status);
    
    /**
     * 根据供应商状态查找供应商
     */
    List<Supplier> findByStatusOrderByName(Supplier.SupplierStatus status);
    
    /**
     * 根据供应商名称模糊查询
     */
    @Query("SELECT s FROM Supplier s WHERE s.name LIKE %:name% AND s.status = :status ORDER BY s.name")
    List<Supplier> findByNameContainingAndStatus(@Param("name") String name, @Param("status") Supplier.SupplierStatus status);
    
    /**
     * 根据联系人模糊查询
     */
    @Query("SELECT s FROM Supplier s WHERE s.contactPerson LIKE %:contactPerson% AND s.status = :status ORDER BY s.name")
    List<Supplier> findByContactPersonContainingAndStatus(@Param("contactPerson") String contactPerson, @Param("status") Supplier.SupplierStatus status);
    
    /**
     * 根据联系电话查找供应商
     */
    Optional<Supplier> findByPhone(String phone);
    
    /**
     * 检查供应商编码是否存在
     */
    boolean existsByCode(String code);
    
    /**
     * 检查联系电话是否存在
     */
    boolean existsByPhone(String phone);
    
    /**
     * 获取活跃供应商数量
     */
    Long countByStatus(Supplier.SupplierStatus status);
    
    /**
     * 根据多个条件查询供应商（分页）
     */
    @Query("SELECT s FROM Supplier s WHERE " +
           "(:name IS NULL OR s.name LIKE %:name%) AND " +
           "(:contactPerson IS NULL OR s.contactPerson LIKE %:contactPerson%) AND " +
           "(:phone IS NULL OR s.phone LIKE %:phone%) AND " +
           "(:status IS NULL OR s.status = :status) " +
           "ORDER BY s.name")
    Page<Supplier> findByConditions(@Param("name") String name,
                                   @Param("contactPerson") String contactPerson,
                                   @Param("phone") String phone,
                                   @Param("status") Supplier.SupplierStatus status,
                                   Pageable pageable);
    
    /**
     * 获取所有活跃供应商
     */
    @Query("SELECT s FROM Supplier s WHERE s.status = 'ACTIVE' ORDER BY s.name")
    List<Supplier> findAllActiveSuppliers();
    
    /**
     * 根据供应商名称精确查询
     */
    Optional<Supplier> findByName(String name);
    
    /**
     * 根据供应商名称和状态精确查询
     */
    Optional<Supplier> findByNameAndStatus(String name, Supplier.SupplierStatus status);
}

