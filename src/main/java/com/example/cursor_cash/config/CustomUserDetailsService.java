package com.example.cursor_cash.config;

import com.example.cursor_cash.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 自定义用户详情服务
 * 专门用于Spring Security认证，避免循环依赖
 */
@Service
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("加载用户详情，用户名: {}", username);
        try {
            UserDetails userDetails = userRepository.findByUsernameAndStatus(username, true)
                    .orElseThrow(() -> new UsernameNotFoundException("用户不存在或已被禁用: " + username));
            log.info("用户详情加载成功，用户: {}, 角色: {}", username, userDetails.getAuthorities());
            return userDetails;
        } catch (UsernameNotFoundException e) {
            log.warn("用户不存在或已被禁用: {}", username);
            throw e;
        } catch (Exception e) {
            log.error("加载用户详情时发生错误，用户名: {}, 错误: {}", username, e.getMessage(), e);
            throw e;
        }
    }
}
