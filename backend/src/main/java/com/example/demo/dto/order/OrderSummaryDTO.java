package com.example.demo.dto.order;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder 
public class OrderSummaryDTO {
    private Integer orderId;
    private String orderStatus;
    private LocalDateTime orderDate;
    private BigDecimal finalAmount; 
    private String paymentMethod;
    private String successMessage; 
    
    private String paymentUrl; 
}