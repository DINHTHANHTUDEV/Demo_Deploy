package com.example.demo.controller.user;

import com.example.demo.dto.review.CreateReviewRequestDTO;
import com.example.demo.dto.review.ProductReviewDTO;
import com.example.demo.service.ProductReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; 
import org.springframework.security.core.Authentication; 
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products/{productId}/reviews") 
@RequiredArgsConstructor
public class ProductReviewController {

    private final ProductReviewService reviewService;

    
    
    
    @GetMapping
    public ResponseEntity<Page<ProductReviewDTO>> getProductReviews(
            @PathVariable Integer productId,
            
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<ProductReviewDTO> reviewPage = reviewService.getApprovedReviewsByProductId(productId, pageable);
        return ResponseEntity.ok(reviewPage);
    }

    
    
    
    @PostMapping
    @PreAuthorize("isAuthenticated()") 
    public ResponseEntity<ProductReviewDTO> createProductReview(
            @PathVariable Integer productId,
            @Valid @RequestBody CreateReviewRequestDTO reviewRequest,
            Authentication authentication) { 

        if (authentication == null || !authentication.isAuthenticated()) {
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String username = authentication.getName(); 

        ProductReviewDTO createdReview = reviewService.createReview(productId, reviewRequest, username);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(createdReview);
    }

    
}