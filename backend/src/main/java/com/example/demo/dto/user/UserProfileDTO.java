package com.example.demo.dto.user;
import lombok.Data;
import java.time.LocalDateTime;


@Data
public class UserProfileDTO {
    private Integer id;
    private String username;
    private String fullName;
    
    private LocalDateTime createdAt;
    private String tier; 
    private java.math.BigDecimal totalSpent; 
    
    
    
}