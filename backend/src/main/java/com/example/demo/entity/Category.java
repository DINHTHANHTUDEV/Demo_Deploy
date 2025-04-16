package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "categories") // Đổi tên bảng
@Getter
@Setter
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Integer cho SERIAL

    @Column(name = "name", nullable = false, unique = true, length = 255) // Tên cột đã đúng
    private String name;

    @Column(name = "slug", nullable = false, unique = true, length = 255) // Tên cột đã đúng
    private String slug;


    @Column(name = "description",columnDefinition = "TEXT") // Bỏ columnDefinition, tên cột đã đúng
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false) // Tên cột đã đúng
    @CreationTimestamp
    private LocalDateTime createdAt; // LocalDateTime cho TIMESTAMP

    @Column(name = "updated_at", nullable = false) // Tên cột đã đúng
    @UpdateTimestamp
    private LocalDateTime updatedAt; // LocalDateTime cho TIMESTAMP

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private Set<Product> products;
}