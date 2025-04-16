// src/main/java/com/example/demo/entity/Article.java
package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "articles", indexes = { // Đổi tên bảng và tên index
        @Index(name = "idx_article_slug", columnList = "slug", unique = true),
        @Index(name = "idx_article_published_status", columnList = "is_published, published_at") // Đảm bảo tên cột khớp
})
@Getter
@Setter
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Long cho BIGSERIAL

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false) // Tên cột đã đúng
    private User user;

    @Column(name = "title", nullable = false, length = 255) // Tên cột đã đúng
    private String title;

    @Column(name = "slug", nullable = false, unique = true, length = 300) // Tên cột đã đúng
    private String slug;

    @Column(name = "content", nullable = false,columnDefinition = "TEXT") // Bỏ columnDefinition
    private String content;

    @Column(name = "excerpt", length = 500) // Tên cột đã đúng
    private String excerpt;

    @Column(name = "featured_image_url", length = 512) // Tên cột đã đúng
    private String featuredImageUrl;

    @Column(name = "is_published", nullable = false) // Tên cột đã đúng
    private Boolean isPublished = false; // Boolean cho BOOLEAN

    @Column(name = "published_at") // Tên cột đã đúng
    private LocalDateTime publishedAt; // LocalDateTime cho TIMESTAMP

    @Column(name = "created_at", nullable = false, updatable = false) // Tên cột đã đúng
    @CreationTimestamp
    private LocalDateTime createdAt; // LocalDateTime cho TIMESTAMP

    @Column(name = "updated_at", nullable = false) // Tên cột đã đúng
    @UpdateTimestamp
    private LocalDateTime updatedAt; // LocalDateTime cho TIMESTAMP
}