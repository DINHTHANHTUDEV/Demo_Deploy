package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items") // Đổi tên bảng
@Getter
@Setter
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Integer cho SERIAL

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false) // Tên cột đã đúng
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id") // Tên cột đã đúng
    private Product product;

    @Column(name = "quantity", nullable = false) // Tên cột đã đúng
    private Integer quantity;

    @Column(name = "price_at_purchase", nullable = false, precision = 18, scale = 2) // Tên cột đã đúng
    private BigDecimal priceAtPurchase;
}