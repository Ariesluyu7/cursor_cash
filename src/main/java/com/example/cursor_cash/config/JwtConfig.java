package com.example.cursor_cash.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT工具类
 */
@Component
@ConfigurationProperties(prefix = "jwt")
@Slf4j
public class JwtConfig {

    private String secret;

    private Long expiration;

    @PostConstruct
    public void init() {
        log.info("JWT配置初始化 - Secret: {}, Expiration: {}ms", 
                secret != null ? "已设置(长度:" + secret.length() + ")" : "未设置", 
                expiration);
    }

    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        log.info("获取JWT签名密钥，secret长度: {}", secret != null ? secret.length() : 0);
        if (secret == null || secret.isEmpty()) {
            log.error("JWT secret为空，无法生成签名密钥");
            throw new IllegalStateException("JWT secret不能为空");
        }
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * 从token中获取用户名
     */
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    /**
     * 从token中获取过期时间
     */
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    /**
     * 从token中获取指定信息
     */
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    /**
     * 从token中获取所有信息
     */
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 检查token是否过期
     */
    private Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    /**
     * 生成token
     */
    public String generateToken(UserDetails userDetails) {
        log.info("开始生成JWT token，用户: {}", userDetails.getUsername());
        Map<String, Object> claims = new HashMap<>();
        String token = createToken(claims, userDetails.getUsername());
        log.info("JWT token生成完成，长度: {}", token.length());
        return token;
    }

    /**
     * 创建token
     */
    private String createToken(Map<String, Object> claims, String subject) {
        log.info("创建JWT token，主题: {}, 过期时间: {}ms", subject, expiration);
        try {
            long expirationTime = expiration != null ? expiration : 86400000L; // 默认24小时
            String token = Jwts.builder()
                    .setClaims(claims)
                    .setSubject(subject)
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                    .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                    .compact();
            log.info("JWT token创建成功");
            return token;
        } catch (Exception e) {
            log.error("JWT token创建失败: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 验证token
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = getUsernameFromToken(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        log.info("设置JWT secret，长度: {}", secret != null ? secret.length() : 0);
        this.secret = secret;
    }

    public Long getExpiration() {
        return expiration;
    }

    public void setExpiration(Long expiration) {
        log.info("设置JWT expiration: {}ms", expiration);
        this.expiration = expiration;
    }
}
