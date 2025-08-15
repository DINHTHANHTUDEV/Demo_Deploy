package com.example.demo.dto.review;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateReviewRequestDTO {

    

    @NotNull(message = "Rating cannot be null")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Byte rating;

    @Size(max = 2000, message = "Comment cannot exceed 2000 characters") 
    private String comment; 

    
}