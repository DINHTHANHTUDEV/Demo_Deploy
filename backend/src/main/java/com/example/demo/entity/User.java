// src/main/java/com/example/demo/entity/User.java
package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.HashSet; // Import HashSet nếu khởi tạo Set

@Entity
@Table(name = "users", indexes = { // Tên bảng đã đúng, thêm index nếu cần
        @Index(name = "uk_users_username", columnList = "username", unique = true),
        @Index(name = "idx_users_tier", columnList = "tier"),
        @Index(name = "idx_users_isactive", columnList = "is_active")
})
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Integer cho SERIAL

    @Column(name = "username", nullable = false, unique = true, length = 100) // Tên cột đã đúng
    private String username;

    @Column(name = "password", nullable = false, length = 255) // Tên cột đã đúng
    private String password;

    @Column(name = "full_name", length = 150) // Tên cột đã đúng
    private String fullName;

    @Column(name = "role", nullable = false, length = 50) // Tên cột đã đúng
    private String role;

    @Column(name = "created_at", nullable = false, updatable = false) // Tên cột đã đúng
    @CreationTimestamp
    private LocalDateTime createdAt; // LocalDateTime cho TIMESTAMP

    @Column(name = "total_spent", nullable = false, precision = 18, scale = 2) // Tên cột đã đúng
    private BigDecimal totalSpent = BigDecimal.ZERO;

    @Column(name = "tier", nullable = false, length = 20) // Tên cột đã đúng
    private String tier = "BRONZE";

    @Column(name = "is_active", nullable = false) // Tên cột đã đúng
    private Boolean isActive = true; // Boolean cho BOOLEAN

    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    private Set<ProductReview> reviews = new HashSet<>(); // Khởi tạo Set

    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    private Set<Article> articles = new HashSet<>(); // Khởi tạo Set

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<Address> addresses = new HashSet<>(); // Khởi tạo Set

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private Set<Order> orders = new HashSet<>(); // Khởi tạo Set
}