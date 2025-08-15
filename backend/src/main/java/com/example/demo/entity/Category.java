package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "categories") 
@Getter
@Setter
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; 

    @Column(name = "name", nullable = false, unique = true, length = 255) 
    private String name;

    @Column(name = "slug", nullable = false, unique = true, length = 255) 
    private String slug;


    @Column(name = "description",columnDefinition = "TEXT") 
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false) 
    @CreationTimestamp
    private LocalDateTime createdAt; 

    @Column(name = "updated_at", nullable = false) 
    @UpdateTimestamp
    private LocalDateTime updatedAt; 

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private Set<Product> products;
}