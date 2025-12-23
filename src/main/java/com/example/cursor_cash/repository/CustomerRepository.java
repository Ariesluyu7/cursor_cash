package com.example.cursor_cash.repository;

import com.example.cursor_cash.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 客户Repository
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    /**
     * 根据客户编码查找客户
     */
    Optional<Customer> findByCode(String code);
    
    /**
     * 根据客户编码和状态查找客户
     */
    Optional<Customer> findByCodeAndStatus(String code, Customer.CustomerStatus status);
    
    /**
     * 根据客户状态查找客户
     */
    List<Customer> findByStatusOrderByName(Customer.CustomerStatus status);
    
    /**
     * 根据客户名称模糊查询
     */
    @Query("SELECT c FROM Customer c WHERE c.name LIKE %:name% AND c.status = :status ORDER BY c.name")
    List<Customer> findByNameContainingAndStatus(@Param("name") String name, @Param("status") Customer.CustomerStatus status);
    
    /**
     * 根据联系人模糊查询
     */
    @Query("SELECT c FROM Customer c WHERE c.contactPerson LIKE %:contactPerson% AND c.status = :status ORDER BY c.name")
    List<Customer> findByContactPersonContainingAndStatus(@Param("contactPerson") String contactPerson, @Param("status") Customer.CustomerStatus status);
    
    /**
     * 根据联系电话查找客户
     */
    Optional<Customer> findByPhone(String phone);
    
    /**
     * 检查客户编码是否存在
     */
    boolean existsByCode(String code);
    
    /**
     * 检查联系电话是否存在
     */
    boolean existsByPhone(String phone);
    
    /**
     * 获取活跃客户数量
     */
    Long countByStatus(Customer.CustomerStatus status);
    
    /**
     * 根据多个条件查询客户（分页）
     */
    @Query("SELECT c FROM Customer c WHERE " +
           "(:name IS NULL OR c.name LIKE %:name%) AND " +
           "(:contactPerson IS NULL OR c.contactPerson LIKE %:contactPerson%) AND " +
           "(:phone IS NULL OR c.phone LIKE %:phone%) AND " +
           "(:status IS NULL OR c.status = :status) " +
           "ORDER BY c.name")
    Page<Customer> findByConditions(@Param("name") String name,
                                   @Param("contactPerson") String contactPerson,
                                   @Param("phone") String phone,
                                   @Param("status") Customer.CustomerStatus status,
                                   Pageable pageable);
    
    /**
     * 获取所有活跃客户
     */
    @Query("SELECT c FROM Customer c WHERE c.status = 'ACTIVE' ORDER BY c.name")
    List<Customer> findAllActiveCustomers();
    
    /**
     * 根据客户名称精确查询
     */
    Optional<Customer> findByName(String name);
    
    /**
     * 根据客户名称和状态精确查询
     */
    Optional<Customer> findByNameAndStatus(String name, Customer.CustomerStatus status);
}

