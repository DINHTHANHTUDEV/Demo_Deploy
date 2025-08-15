package com.example.demo.dto.order;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminOrderListDTO {
    private Integer orderId;
    private LocalDateTime orderDate;
    private String customerInfo; 
    private BigDecimal totalAmount;
    private String status;
    private String paymentMethod;
    
}