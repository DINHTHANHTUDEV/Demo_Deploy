package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_transactions", indexes = { // Đổi tên bảng và tên index
        @Index(name = "idx_paymenttransactions_orderid", columnList = "order_id"),
        @Index(name = "idx_paymenttransactions_gatewayid", columnList = "gateway_transaction_id")
})
@Getter
@Setter
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Long cho BIGSERIAL

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false) // Tên cột đã đúng
    private Order order;

    @Column(name = "gateway_transaction_id", length = 255) // Tên cột đã đúng
    private String gatewayTransactionId;

    @Column(name = "payment_gateway", nullable = false, length = 50) // Tên cột đã đúng
    private String paymentGateway;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2) // Tên cột đã đúng
    private BigDecimal amount;

    @Column(name = "status", nullable = false, length = 50) // Tên cột đã đúng
    private String status;

    @Column(name = "transaction_time", nullable = false) // Tên cột đã đúng
    private LocalDateTime transactionTime; // LocalDateTime cho TIMESTAMP


    @Column(name = "raw_response",columnDefinition = "TEXT") // Bỏ columnDefinition, tên cột đã đúng
    private String rawResponse;

    @Column(name = "created_at", nullable = false, updatable = false) // Tên cột đã đúng
    @CreationTimestamp
    private LocalDateTime createdAt; // LocalDateTime cho TIMESTAMP
}