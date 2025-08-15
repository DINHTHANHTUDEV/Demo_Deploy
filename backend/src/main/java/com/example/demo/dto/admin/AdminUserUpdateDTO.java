package com.example.demo.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminUserUpdateDTO {
    
    @Size(max = 150, message = "Full name cannot exceed 150 characters")
    private String fullName; 

    @NotBlank(message = "Role is required") 
    @Pattern(regexp = "ADMIN|CUSTOMER|SHIPPER", message = "Role must be ADMIN or CUSTOMER or SHIPPER")
    private String role;

    @NotNull(message = "Active status is required") 
    private Boolean isActive;
}