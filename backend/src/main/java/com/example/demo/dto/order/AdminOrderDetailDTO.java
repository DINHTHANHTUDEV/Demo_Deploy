package com.example.demo.dto.order;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AdminOrderDetailDTO {
    
    private Integer orderId;
    private LocalDateTime orderDate;
    private String status;
    private String paymentMethod;
    private String orderNote;

    
    private Integer userId; 
    private String username; 
    private String guestEmail; 

    
    private String shippingRecipientName;
    private String shippingRecipientPhone;
    private String shippingStreetAddress;
    private String shippingWard;
    private String shippingDistrict;
    private String shippingCity;

    
    private String shippingMethodName;
    private BigDecimal shippingCost;

    
    private String promotionCode; 
    private BigDecimal discountAmount;

    
    private List<OrderItemSummaryDTO> items; 

    
    private BigDecimal subtotal; 
    private BigDecimal totalAmount; 

    
}