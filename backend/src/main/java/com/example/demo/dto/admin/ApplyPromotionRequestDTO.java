package com.example.demo.dto.admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApplyPromotionRequestDTO {
    @NotBlank(message = "Promotion code cannot be blank")
    private String code;
    
    
    
}