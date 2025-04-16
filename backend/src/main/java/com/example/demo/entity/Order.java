package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.HashSet; // Import HashSet nếu khởi tạo Set

@Entity
@Table(name = "orders") // Tên bảng đã đúng
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Integer cho SERIAL

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id") // Tên cột đã đúng
    private User user;

    @Column(name = "guest_email", length = 255) // Tên cột đã đúng
    private String guestEmail;

    @Column(name = "customer_name", length = 150) // Tên cột đã đúng
    private String customerName;
    @Column(name = "customer_phone", length = 20) // Tên cột đã đúng
    private String customerPhone;
    @Column(name = "customer_address", length = 500) // Tên cột đã đúng
    private String customerAddress;

    @Column(name = "shipping_recipient_name", length = 150) // Tên cột đã đúng
    private String shippingRecipientName;
    @Column(name = "shipping_recipient_phone", length = 20) // Tên cột đã đúng
    private String shippingRecipientPhone;
    @Column(name = "shipping_street_address", length = 500) // Tên cột đã đúng
    private String shippingStreetAddress;
    @Column(name = "shipping_ward", length = 100) // Tên cột đã đúng
    private String shippingWard;
    @Column(name = "shipping_district", length = 100) // Tên cột đã đúng
    private String shippingDistrict;
    @Column(name = "shipping_city", length = 100) // Tên cột đã đúng
    private String shippingCity;

    // @Column(name = "billing_recipient_name", length = 150) ... // Tương tự nếu có

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_address_id") // Tên cột đã đúng
    private Address shippingAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "billing_address_id") // Tên cột đã đúng
    private Address billingAddress;

    @Column(name = "total_amount", nullable = false, precision = 18, scale = 2) // Tên cột đã đúng
    private BigDecimal totalAmount;

    @Column(name = "status", length = 50) // Tên cột đã đúng
    private String status;

    @Column(name = "order_date", nullable = false, updatable = false) // Tên cột đã đúng
    @CreationTimestamp // Sử dụng CreationTimestamp nếu order_date = created_at
    private LocalDateTime orderDate; // LocalDateTime cho TIMESTAMP

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<OrderItem> orderItems = new HashSet<>(); // Khởi tạo Set

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_id") // Tên cột đã đúng
    private Promotion promotion;

    @Column(name = "discount_amount", nullable = false, precision = 18, scale = 2) // Tên cột đã đúng
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_method_id") // Tên cột đã đúng
    private ShippingMethod shippingMethod;

    @Column(name = "shipping_cost", nullable = false, precision = 18, scale = 2) // Tên cột đã đúng
    private BigDecimal shippingCost = BigDecimal.ZERO;

    @Column(name = "payment_method", length = 50) // Tên cột đã đúng
    private String paymentMethod;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<PaymentTransaction> paymentTransactions = new HashSet<>(); // Khởi tạo Set

    @Column(name = "order_note", length = 500) // Tên cột đã đúng
    private String orderNote;
}