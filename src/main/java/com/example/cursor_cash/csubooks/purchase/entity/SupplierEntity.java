package com.example.cursor_cash.csubooks.purchase.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 供应商实体
 * 对应表：supplier
 */
@Entity
@Table(name = "supplier")
@Data
@EqualsAndHashCode(callSuper = false)
public class SupplierEntity {
    
    @Id
    @Column(name = "id", length = 45)
    private String id;
    
    /**
     * 账套ID
     */
    @Column(name = "book_id", length = 45, nullable = false)
    private String bookId;
    
    /**
     * 供应商名称
     */
    @Column(name = "name", length = 200, nullable = false)
    private String name;
    
    /**
     * 供应商编码
     */
    @Column(name = "code", length = 50)
    private String code;
    
    /**
     * 联系人
     */
    @Column(name = "contact_person", length = 100)
    private String contactPerson;
    
    /**
     * 联系电话
     */
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;
    
    /**
     * 联系邮箱
     */
    @Column(name = "contact_email", length = 100)
    private String contactEmail;
    
    /**
     * 地址
     */
    @Column(name = "address", length = 500)
    private String address;
    
    /**
     * 税号
     */
    @Column(name = "tax_number", length = 50)
    private String taxNumber;
    
    /**
     * 开户银行
     */
    @Column(name = "bank_name", length = 200)
    private String bankName;
    
    /**
     * 银行账号
     */
    @Column(name = "bank_account", length = 50)
    private String bankAccount;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 状态：0-禁用，1-启用
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;
    
    @Column(name = "created_by", length = 45)
    private String createdBy;
    
    @Column(name = "created_date")
    private LocalDateTime createdDate;
    
    @Column(name = "modified_by", length = 45)
    private String modifiedBy;
    
    @Column(name = "modified_date")
    private LocalDateTime modifiedDate;
    
    /**
     * 删除标记：n-未删除，y-已删除
     */
    @Column(name = "deleted", length = 1)
    private String deleted = "n";
    
    @PrePersist
    protected void onCreate() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
        if (deleted == null) {
            deleted = "n";
        }
        if (status == null) {
            status = 1;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        modifiedDate = LocalDateTime.now();
    }
}

