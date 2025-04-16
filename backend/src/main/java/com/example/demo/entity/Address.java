package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
// import java.util.Set; // Bỏ comment nếu cần OneToMany đến Orders

@Entity
@Table(name = "addresses") // Đổi tên bảng thành lowercase_underscore
@Getter
@Setter
public class Address {

    @Id
    // GenerationType.IDENTITY thường hoạt động với SERIAL/BIGSERIAL
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Giữ Long vì có thể là BIGSERIAL

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false) // Tên cột đã đúng
    private User user;

    @Column(name = "recipient_name", nullable = false, length = 150) // Tên cột đã đúng
    private String recipientName;

    @Column(name = "recipient_phone", nullable = false, length = 20) // Tên cột đã đúng
    private String recipientPhone;

    @Column(name = "street_address", nullable = false, length = 500) // Tên cột đã đúng
    private String streetAddress;

    @Column(name = "ward", length = 100) // Tên cột đã đúng
    private String ward;

    @Column(name = "district", nullable = false, length = 100) // Tên cột đã đúng
    private String district;

    @Column(name = "city", nullable = false, length = 100) // Tên cột đã đúng
    private String city;

    // Bỏ cột country nếu không có trong SQL migration
    // @Column(name = "country", nullable = false, length = 10)
    // private String country = "VN";

    @Column(name = "is_default_shipping", nullable = false) // Tên cột đã đúng
    private Boolean isDefaultShipping = false; // Đổi thành Boolean cho BOOLEAN

    @Column(name = "is_default_billing", nullable = false) // Tên cột đã đúng
    private Boolean isDefaultBilling = false; // Đổi thành Boolean cho BOOLEAN

    @Column(name = "created_at", nullable = false, updatable = false) // Tên cột đã đúng
    @CreationTimestamp
    private LocalDateTime createdAt; // LocalDateTime cho TIMESTAMP

    @Column(name = "updated_at", nullable = false) // Tên cột đã đúng
    @UpdateTimestamp
    private LocalDateTime updatedAt; // LocalDateTime cho TIMESTAMP

    // Quan hệ ngược lại tới Orders nếu cần
    // @OneToMany(mappedBy = "shippingAddress")
    // private Set<Order> ordersShippedHere;
}