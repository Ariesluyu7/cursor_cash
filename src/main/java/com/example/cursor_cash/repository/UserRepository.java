package com.example.cursor_cash.repository;

import com.example.cursor_cash.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户Repository
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 根据用户名和状态查找用户
     */
    Optional<User> findByUsernameAndStatus(String username, Boolean status);
    
    /**
     * 根据角色查找用户
     */
    List<User> findByRole(User.UserRole role);
    
    /**
     * 根据状态查找用户
     */
    List<User> findByStatus(Boolean status);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 根据真实姓名模糊查询
     */
    @Query("SELECT u FROM User u WHERE u.realName LIKE %:realName% AND u.status = true")
    List<User> findByRealNameContaining(@Param("realName") String realName);
    
    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(String email);
    
    /**
     * 根据手机号查找用户
     */
    Optional<User> findByPhone(String phone);
    
    /**
     * 根据状态统计用户数量
     */
    long countByStatus(Boolean status);
    
    /**
     * 根据角色统计用户数量
     */
    long countByRole(User.UserRole role);
}

