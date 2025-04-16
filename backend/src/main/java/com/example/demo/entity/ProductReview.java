package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_reviews", indexes = { // Đổi tên bảng và tên index
        @Index(name = "idx_productreviews_productid", columnList = "product_id"),
        @Index(name = "idx_productreviews_userid", columnList = "user_id")
})
@Getter
@Setter
public class ProductReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Long cho BIGSERIAL

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false) // Tên cột đã đúng
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false) // Tên cột đã đúng
    private User user;

    @Column(name = "rating", nullable = false) // Tên cột đã đúng
    private byte rating; // Short hoặc Byte cho SMALLINT

    @Column(name = "comment",columnDefinition = "TEXT") // Bỏ columnDefinition, tên cột đã đúng
    private String comment;

    @Column(name = "is_approved", nullable = false) // Tên cột đã đúng
    private Boolean isApproved = true; // Boolean cho BOOLEAN

    @Column(name = "created_at", nullable = false, updatable = false) // Tên cột đã đúng
    @CreationTimestamp
    private LocalDateTime createdAt; // LocalDateTime cho TIMESTAMP

    @Column(name = "updated_at", nullable = false) // Tên cột đã đúng
    @UpdateTimestamp
    private LocalDateTime updatedAt; // LocalDateTime cho TIMESTAMP
}