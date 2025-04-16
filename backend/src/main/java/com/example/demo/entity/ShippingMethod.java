package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "shipping_methods", indexes = { // Đổi tên bảng và tên index
        @Index(name = "uk_shippingmethods_name", columnList = "name", unique = true)
})
@Getter
@Setter
public class ShippingMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Integer cho SERIAL

    @Column(name = "name", nullable = false, unique = true, length = 100) // Tên cột đã đúng
    private String name;

    @Column(name = "description", length = 255) // Tên cột đã đúng
    private String description;

    @Column(name = "base_cost", nullable = false, precision = 18, scale = 2) // Tên cột đã đúng
    private BigDecimal baseCost;

    @Column(name = "estimated_days_min") // Tên cột đã đúng
    private Integer estimatedDaysMin;

    @Column(name = "estimated_days_max") // Tên cột đã đúng
    private Integer estimatedDaysMax;

    @Column(name = "is_active", nullable = false) // Tên cột đã đúng
    private Boolean isActive = true; // Boolean cho BOOLEAN
}