package com.example.demo.dto.promotion;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppliedPromotionDTO {
    private boolean success; 
    private String message; 
    private String appliedCode; 
    private BigDecimal discountAmount; 
    private BigDecimal finalAmount; 
    private Integer promotionId; 
}