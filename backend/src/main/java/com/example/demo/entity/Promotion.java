// src/main/java/com/example/demo/entity/Promotion.java
package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.HashSet; // Import HashSet nếu khởi tạo Set

@Entity
@Table(name = "promotions", indexes = { // Đổi tên bảng và tên index
        @Index(name = "idx_promotions_code", columnList = "code", unique = true),
        @Index(name = "idx_promotions_isactive_dates", columnList = "is_active, start_date, end_date")
})
@Getter
@Setter
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Integer cho SERIAL

    @Column(name = "code", nullable = false, unique = true, length = 50) // Tên cột đã đúng
    private String code;

    @Column(name = "name", length = 255) // Tên cột đã đúng
    private String name;

    @Column(name = "description", length = 500) // Tên cột đã đúng
    private String description;

    @Column(name = "discount_type", nullable = false, length = 20) // Tên cột đã đúng
    private String discountType;

    @Column(name = "discount_value", nullable = false, precision = 18, scale = 2) // Tên cột đã đúng
    private BigDecimal discountValue;

    @Column(name = "start_date", nullable = false) // Tên cột đã đúng
    private LocalDateTime startDate; // LocalDateTime cho TIMESTAMP

    @Column(name = "end_date", nullable = false) // Tên cột đã đúng
    private LocalDateTime endDate; // LocalDateTime cho TIMESTAMP

    @Column(name = "max_usage") // Tên cột đã đúng
    private Integer maxUsage;

    @Column(name = "current_usage", nullable = false) // Tên cột đã đúng
    private Integer currentUsage = 0;

    @Column(name = "min_order_value", precision = 18, scale = 2) // Tên cột đã đúng
    private BigDecimal minOrderValue;

    @Column(name = "is_active", nullable = false) // Tên cột đã đúng
    private Boolean isActive = true; // Boolean cho BOOLEAN

    @Column(name = "created_at", nullable = false, updatable = false) // Tên cột đã đúng
    @CreationTimestamp
    private LocalDateTime createdAt; // LocalDateTime cho TIMESTAMP

    @Column(name = "updated_at", nullable = false) // Tên cột đã đúng
    @UpdateTimestamp
    private LocalDateTime updatedAt; // LocalDateTime cho TIMESTAMP

    @Column(name = "target_tiers", length = 100) // Tên cột đã đúng
    private String targetTiers;

    @OneToMany(mappedBy = "promotion", fetch = FetchType.LAZY)
    private Set<Order> orders = new HashSet<>(); // Khởi tạo Set
}