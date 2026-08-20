package com.blogapp.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class) // Intercepts saves/updates to inject audit values
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at", updatable = false, nullable = false)
    @CreatedDate // Handles creation time tracking automatically
    private LocalDateTime createdAt;

    @Column(name = "created_by", updatable = false)
    @CreatedBy // Automatically captures who created the record
    private String createdBy;

    @Column(name = "last_updated_at")
    @LastModifiedDate // Overwrites with current time whenever record changes
    private LocalDateTime lastUpdatedAt;

    @Column(name = "last_updated_by")
    @LastModifiedBy // Automatically captures who modified the record
    private String lastUpdatedBy;
}