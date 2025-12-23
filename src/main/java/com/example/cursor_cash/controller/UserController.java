package com.example.cursor_cash.controller;

import com.example.cursor_cash.common.Result;
import com.example.cursor_cash.entity.User;
import com.example.cursor_cash.service.UserService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole(User.UserRole.ACCOUNTANT); // 默认角色为会计
        user.setStatus(true); // 默认启用
        
        User createdUser = userService.createUser(user);
        return Result.success("用户注册成功", createdUser);
    }
    
    /**
     * 更新当前用户信息
     */
    @PutMapping("/profile")
    public Result<User> updateProfile(@Valid @RequestBody UpdateProfileRequest request, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        
        // 只允许更新非敏感信息
        currentUser.setRealName(request.getRealName());
        currentUser.setEmail(request.getEmail());
        currentUser.setPhone(request.getPhone());
        
        User updatedUser = userService.updateUser(currentUser);
        return Result.success("用户信息更新成功", updatedUser);
    }
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    public Result<Map<String, Object>> getProfile(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("email", user.getEmail());
        userInfo.put("phone", user.getPhone());
        userInfo.put("role", user.getRole());
        userInfo.put("roleDescription", user.getRole().getDescription());
        userInfo.put("status", user.getStatus());
        userInfo.put("createdAt", user.getCreatedAt());
        userInfo.put("updatedAt", user.getUpdatedAt());
        
        return Result.success(userInfo);
    }
    
    /**
     * 修改密码
     */
    @PutMapping("/change-password")
    public Result<String> changePassword(@Valid @RequestBody ChangePasswordRequest request, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        
        userService.changePassword(currentUser.getId(), request.getOldPassword(), request.getNewPassword());
        
        return Result.success("密码修改成功");
    }
    
    /**
     * 获取用户统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = userService.getUserStatistics();
        return Result.success(statistics);
    }
    
    /**
     * 注册请求类
     */
    public static class RegisterRequest {
        private String username;
        private String password;
        private String realName;
        private String email;
        private String phone;
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
        
        public String getRealName() {
            return realName;
        }
        
        public void setRealName(String realName) {
            this.realName = realName;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getPhone() {
            return phone;
        }
        
        public void setPhone(String phone) {
            this.phone = phone;
        }
    }
    
    /**
     * 更新资料请求类
     */
    public static class UpdateProfileRequest {
        private String realName;
        private String email;
        private String phone;
        
        public String getRealName() {
            return realName;
        }
        
        public void setRealName(String realName) {
            this.realName = realName;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getPhone() {
            return phone;
        }
        
        public void setPhone(String phone) {
            this.phone = phone;
        }
    }
    
    /**
     * 修改密码请求类
     */
    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
        
        public String getOldPassword() {
            return oldPassword;
        }
        
        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }
        
        public String getNewPassword() {
            return newPassword;
        }
        
        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
}
