package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.HashSet; 

@Entity
@Table(name = "products", indexes = { 
        @Index(name = "idx_products_slug", columnList = "slug", unique = true) 
})
@Getter
@Setter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; 

    @Column(name = "name", nullable = false, length = 255) 
    private String name;

    @Column(name = "slug", nullable = false, unique = true, length = 255) 
    private String slug;


    @Column(name = "description",columnDefinition = "TEXT") 
    private String description;

    @Column(name = "price", nullable = false, precision = 18, scale = 2) 
    private BigDecimal price;

    @Column(name = "stock", nullable = false) 
    private Integer stock = 0; 

    @Column(name = "image_url", length = 512) 
    private String imageUrl;

    @Column(name = "dimensions", length = 100) 
    private String dimensions;

    @Column(name = "material", length = 100) 
    private String material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id") 
    private Category category;

    @Column(name = "created_at", nullable = false, updatable = false) 
    @CreationTimestamp
    private LocalDateTime createdAt; 

    @Column(name = "updated_at", nullable = false) 
    @UpdateTimestamp
    private LocalDateTime updatedAt; 

    @Column(name = "is_active", nullable = false) 
    private Boolean isActive = true; 

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private Set<OrderItem> orderItems = new HashSet<>(); 

    @OneToMany(mappedBy = "product", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    private Set<ProductReview> reviews = new HashSet<>(); 
}