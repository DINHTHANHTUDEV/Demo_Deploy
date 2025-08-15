package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.HashSet; 

@Entity
@Table(name = "orders") 
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; 

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id") 
    private User user;

    @Column(name = "guest_email", length = 255) 
    private String guestEmail;

    @Column(name = "customer_name", length = 150) 
    private String customerName;
    @Column(name = "customer_phone", length = 20) 
    private String customerPhone;
    @Column(name = "customer_address", length = 500) 
    private String customerAddress;

    @Column(name = "shipping_recipient_name", length = 150) 
    private String shippingRecipientName;
    @Column(name = "shipping_recipient_phone", length = 20) 
    private String shippingRecipientPhone;
    @Column(name = "shipping_street_address", length = 500) 
    private String shippingStreetAddress;
    @Column(name = "shipping_ward", length = 100) 
    private String shippingWard;
    @Column(name = "shipping_district", length = 100) 
    private String shippingDistrict;
    @Column(name = "shipping_city", length = 100) 
    private String shippingCity;

    

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_address_id") 
    private Address shippingAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "billing_address_id") 
    private Address billingAddress;

    @Column(name = "total_amount", nullable = false, precision = 18, scale = 2) 
    private BigDecimal totalAmount;

    @Column(name = "status", length = 50) 
    private String status;

    @Column(name = "order_date", nullable = false, updatable = false) 
    @CreationTimestamp 
    private LocalDateTime orderDate; 

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<OrderItem> orderItems = new HashSet<>(); 

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_id") 
    private Promotion promotion;

    @Column(name = "discount_amount", nullable = false, precision = 18, scale = 2) 
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_method_id") 
    private ShippingMethod shippingMethod;

    @Column(name = "shipping_cost", nullable = false, precision = 18, scale = 2) 
    private BigDecimal shippingCost = BigDecimal.ZERO;

    @Column(name = "payment_method", length = 50) 
    private String paymentMethod;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<PaymentTransaction> paymentTransactions = new HashSet<>(); 

    @Column(name = "order_note", length = 500) 
    private String orderNote;
}