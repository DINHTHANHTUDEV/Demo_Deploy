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
@Table(name = "products", indexes = { // Đổi tên bảng và tên index
        @Index(name = "idx_products_slug", columnList = "slug", unique = true) // Đảm bảo tên cột khớp
})
@Getter
@Setter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Integer cho SERIAL

    @Column(name = "name", nullable = false, length = 255) // Tên cột đã đúng
    private String name;

    @Column(name = "slug", nullable = false, unique = true, length = 255) // Tên cột đã đúng
    private String slug;


    @Column(name = "description",columnDefinition = "TEXT") // Bỏ columnDefinition, tên cột đã đúng
    private String description;

    @Column(name = "price", nullable = false, precision = 18, scale = 2) // Tên cột đã đúng
    private BigDecimal price;

    @Column(name = "stock", nullable = false) // Tên cột đã đúng, nullable = false vì có DEFAULT
    private Integer stock = 0; // Gán giá trị mặc định trong Java

    @Column(name = "image_url", length = 512) // Tên cột đã đúng
    private String imageUrl;

    @Column(name = "dimensions", length = 100) // Tên cột đã đúng
    private String dimensions;

    @Column(name = "material", length = 100) // Tên cột đã đúng
    private String material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id") // Tên cột đã đúng
    private Category category;

    @Column(name = "created_at", nullable = false, updatable = false) // Tên cột đã đúng
    @CreationTimestamp
    private LocalDateTime createdAt; // LocalDateTime cho TIMESTAMP

    @Column(name = "updated_at", nullable = false) // Tên cột đã đúng
    @UpdateTimestamp
    private LocalDateTime updatedAt; // LocalDateTime cho TIMESTAMP

    @Column(name = "is_active", nullable = false) // Tên cột đã đúng
    private Boolean isActive = true; // Boolean cho BOOLEAN

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private Set<OrderItem> orderItems = new HashSet<>(); // Khởi tạo Set

    @OneToMany(mappedBy = "product", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    private Set<ProductReview> reviews = new HashSet<>(); // Khởi tạo Set
}