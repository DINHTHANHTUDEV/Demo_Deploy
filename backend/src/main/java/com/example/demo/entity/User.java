
package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.HashSet; 

@Entity
@Table(name = "users", indexes = { 
        @Index(name = "uk_users_username", columnList = "username", unique = true),
        @Index(name = "idx_users_tier", columnList = "tier"),
        @Index(name = "idx_users_isactive", columnList = "is_active")
})
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; 

    @Column(name = "username", nullable = false, unique = true, length = 100) 
    private String username;

    @Column(name = "password", nullable = false, length = 255) 
    private String password;

    @Column(name = "full_name", length = 150) 
    private String fullName;

    @Column(name = "role", nullable = false, length = 50) 
    private String role;

    @Column(name = "created_at", nullable = false, updatable = false) 
    @CreationTimestamp
    private LocalDateTime createdAt; 

    @Column(name = "total_spent", nullable = false, precision = 18, scale = 2) 
    private BigDecimal totalSpent = BigDecimal.ZERO;

    @Column(name = "tier", nullable = false, length = 20) 
    private String tier = "BRONZE";

    @Column(name = "is_active", nullable = false) 
    private Boolean isActive = true; 

    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    private Set<ProductReview> reviews = new HashSet<>(); 

    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    private Set<Article> articles = new HashSet<>(); 

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<Address> addresses = new HashSet<>(); 

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<Order> orders = new HashSet<>(); 
}