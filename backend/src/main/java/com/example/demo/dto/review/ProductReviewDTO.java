package com.example.demo.dto.review;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProductReviewDTO {
    private Long id;
    private Integer productId; 
    private String username; 
    private String userFullName; 
    private Byte rating;
    private String comment;
    private LocalDateTime createdAt;
    
}