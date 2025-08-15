package com.example.demo.dto.admin;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminUserListDTO {
    private Integer id;
    private String username;
    private String fullName;
    
    private LocalDateTime createdAt;
    private String tier;
    private BigDecimal totalSpent;
    private Boolean isActive;
    private String role; 
}