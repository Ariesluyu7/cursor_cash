package com.example.cursor_cash.service;

import com.example.cursor_cash.common.BusinessException;
import com.example.cursor_cash.entity.User;
import com.example.cursor_cash.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 用户服务类
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    
    /**
     * 创建用户
     */
    public User createUser(User user) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new BusinessException(400, "用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            Optional<User> existingUser = userRepository.findByEmail(user.getEmail());
            if (existingUser.isPresent()) {
                throw new BusinessException(400, "邮箱已被使用");
            }
        }
        
        // 检查手机号是否已存在
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            Optional<User> existingUser = userRepository.findByPhone(user.getPhone());
            if (existingUser.isPresent()) {
                throw new BusinessException(400, "手机号已被使用");
            }
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        return userRepository.save(user);
    }
    
    /**
     * 更新用户
     */
    public User updateUser(User user) {
        User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        
        // 检查用户名是否被其他用户使用
        if (!existingUser.getUsername().equals(user.getUsername()) && 
            userRepository.existsByUsername(user.getUsername())) {
            throw new BusinessException(400, "用户名已存在");
        }
        
        // 检查邮箱是否被其他用户使用
        if (user.getEmail() != null && !user.getEmail().isEmpty() && 
            !user.getEmail().equals(existingUser.getEmail())) {
            Optional<User> emailUser = userRepository.findByEmail(user.getEmail());
            if (emailUser.isPresent() && !emailUser.get().getId().equals(user.getId())) {
                throw new BusinessException(400, "邮箱已被使用");
            }
        }
        
        // 检查手机号是否被其他用户使用
        if (user.getPhone() != null && !user.getPhone().isEmpty() && 
            !user.getPhone().equals(existingUser.getPhone())) {
            Optional<User> phoneUser = userRepository.findByPhone(user.getPhone());
            if (phoneUser.isPresent() && !phoneUser.get().getId().equals(user.getId())) {
                throw new BusinessException(400, "手机号已被使用");
            }
        }
        
        // 更新用户信息
        existingUser.setUsername(user.getUsername());
        existingUser.setRealName(user.getRealName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhone(user.getPhone());
        existingUser.setRole(user.getRole());
        existingUser.setStatus(user.getStatus());
        
        // 如果提供了新密码，则加密更新
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        
        return userRepository.save(existingUser);
    }
    
    /**
     * 根据ID查找用户
     */
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * 根据用户名查找用户
     */
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    /**
     * 根据角色查找用户
     */
    @Transactional(readOnly = true)
    public List<User> findByRole(User.UserRole role) {
        return userRepository.findByRole(role);
    }
    
    /**
     * 根据状态查找用户
     */
    @Transactional(readOnly = true)
    public List<User> findByStatus(Boolean status) {
        return userRepository.findByStatus(status);
    }
    
    /**
     * 根据真实姓名模糊查询
     */
    @Transactional(readOnly = true)
    public List<User> findByRealNameContaining(String realName) {
        return userRepository.findByRealNameContaining(realName);
    }
    
    /**
     * 获取所有用户
     */
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }
    
    /**
     * 删除用户
     */
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        
        // 检查是否可以删除（例如：是否有未完成的业务）
        // 这里可以添加业务逻辑检查
        
        userRepository.delete(user);
    }
    
    /**
     * 启用/禁用用户
     */
    public User toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        
        user.setStatus(!user.getStatus());
        return userRepository.save(user);
    }
    
    /**
     * 修改密码
     */
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(400, "原密码错误");
        }
        
        // 设置新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
    
    /**
     * 获取用户统计信息
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getUserStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总用户数
        Long totalUsers = userRepository.count();
        statistics.put("total", totalUsers);
        
        // 启用用户数
        Long activeUsers = userRepository.countByStatus(true);
        statistics.put("active", activeUsers);
        
        // 禁用用户数
        Long inactiveUsers = userRepository.countByStatus(false);
        statistics.put("inactive", inactiveUsers);
        
        // 按角色统计
        Long accountantCount = userRepository.countByRole(User.UserRole.ACCOUNTANT);
        Long adminCount = userRepository.countByRole(User.UserRole.ADMIN);
        
        Map<String, Long> roleStats = new HashMap<>();
        roleStats.put("accountant", accountantCount);
        roleStats.put("admin", adminCount);
        statistics.put("byRole", roleStats);
        
        return statistics;
    }
}

