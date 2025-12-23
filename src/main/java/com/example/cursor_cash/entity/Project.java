package com.example.cursor_cash.entity;

import javax.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 项目实体类
 */
@Entity
@Table(name = "projects")
@Data
@EqualsAndHashCode(callSuper = false)
public class Project {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 50)
    private String code;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;
    
    @Column(length = 100)
    private String manager;
    
    @Column(name = "contract_amount", precision = 15, scale = 2)
    private BigDecimal contractAmount;
    
    @Column(name = "received_amount", precision = 15, scale = 2)
    private BigDecimal receivedAmount = BigDecimal.ZERO;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectStatus status = ProjectStatus.IN_PROGRESS;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * 获取未收金额
     */
    public BigDecimal getUnreceivedAmount() {
        if (contractAmount == null) {
            return BigDecimal.ZERO;
        }
        return contractAmount.subtract(receivedAmount);
    }
    
    /**
     * 检查是否已收清
     */
    public boolean isReceived() {
        if (contractAmount == null) {
            return true;
        }
        return receivedAmount.compareTo(contractAmount) >= 0;
    }
    
    /**
     * 项目状态枚举
     */
    public enum ProjectStatus {
        IN_PROGRESS("进行中"),
        COMPLETED("已完成");
        
        private final String description;
        
        ProjectStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
