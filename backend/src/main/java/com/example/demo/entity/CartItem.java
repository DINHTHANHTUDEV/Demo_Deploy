package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "cart_items", uniqueConstraints = { // Đổi tên bảng và tên cột trong constraint
        @UniqueConstraint(name = "uk_cartitems_cart_product", columnNames = {"cart_id", "product_id"})
})
@Getter
@Setter
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Long cho BIGSERIAL

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false) // Tên cột đã đúng
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false) // Tên cột đã đúng
    private Product product;

    @Column(name = "quantity", nullable = false) // Tên cột đã đúng
    private Integer quantity; // Integer cho INT

    @Column(name = "created_at", nullable = false, updatable = false) // Tên cột đã đúng
    @CreationTimestamp
    private LocalDateTime createdAt; // LocalDateTime cho TIMESTAMP

    @Column(name = "updated_at", nullable = false) // Tên cột đã đúng
    @UpdateTimestamp
    private LocalDateTime updatedAt; // LocalDateTime cho TIMESTAMP
}