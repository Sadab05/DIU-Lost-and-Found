package com.diu.lostandfound.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import java.time.LocalDateTime;

/**
 * OOP Principle: ABSTRACTION & INHERITANCE.
 *
 * BaseEntity is an abstract parent class annotated with @MappedSuperclass.
 * It cannot be instantiated directly; instead, concrete JPA entities
 * (ItemPost and HelpdeskRequest) inherit its common id and createdAt fields
 * so we avoid duplicating primary key and timestamp code across tables.
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * JPA lifecycle callback that automatically sets the creation timestamp
     * right before the entity is inserted into MySQL.
     */
    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    // Explicit getters and setters (OOP Principle: Encapsulation)

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
