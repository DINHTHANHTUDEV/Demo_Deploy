
package com.example.demo.controller.admin;

import com.example.demo.dto.promotion.CreateUpdatePromotionDTO;
import com.example.demo.dto.promotion.PromotionDTO;
import com.example.demo.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map; 

@RestController
@RequestMapping("/api/admin/promotions") 
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')") 
public class AdminPromotionController {

    private static final Logger logger = LoggerFactory.getLogger(AdminPromotionController.class); 
    private final PromotionService promotionService;

    
    @GetMapping
    public ResponseEntity<Page<PromotionDTO>> getAdminPromotions(
            @RequestParam(required = false) String statusFilter,
            @RequestParam(required = false) String targetTier,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        logger.info("GET /api/admin/promotions - Fetching promotions with filters: status={}, tier={}, pageable={}",
                statusFilter, targetTier, pageable);
        Page<PromotionDTO> promotionPage = promotionService.getAdminPromotions(statusFilter, targetTier, pageable);
        return ResponseEntity.ok(promotionPage);
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<PromotionDTO> getPromotionById(@PathVariable Integer id) {
        logger.info("GET /api/admin/promotions/{} - Fetching promotion details", id);
        PromotionDTO promotion = promotionService.getPromotionById(id);
        return ResponseEntity.ok(promotion);
    }

    
    @PostMapping
    public ResponseEntity<PromotionDTO> createPromotion(@Valid @RequestBody CreateUpdatePromotionDTO dto) {
        logger.info("POST /api/admin/promotions - Creating new promotion with code: {}", dto.getCode());
        PromotionDTO createdPromotion = promotionService.createPromotion(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPromotion);
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<PromotionDTO> updatePromotion(@PathVariable Integer id, @Valid @RequestBody CreateUpdatePromotionDTO dto) {
        logger.info("PUT /api/admin/promotions/{} - Updating promotion fully", id);
        PromotionDTO updatedPromotion = promotionService.updatePromotion(id, dto);
        return ResponseEntity.ok(updatedPromotion);
    }

    
    @PatchMapping("/{id}/status")
    public ResponseEntity<PromotionDTO> togglePromotionStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, Boolean> payload) { 

        
        Boolean newStatus = payload.get("isActive");

        
        if (newStatus == null) {
            logger.warn("PATCH /api/admin/promotions/{}/status - Bad request: missing or null 'isActive' field in payload", id);
            
            return ResponseEntity.badRequest().body(null); 
        }

        logger.info("PATCH /api/admin/promotions/{}/status - Setting isActive to {}", id, newStatus);
        
        
        PromotionDTO updatedPromotion = promotionService.setPromotionStatus(id, newStatus);
        return ResponseEntity.ok(updatedPromotion);
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> handleDeleteRequest(@PathVariable Integer id) {
        logger.warn("DELETE /api/admin/promotions/{} - This endpoint is not intended for status toggling. Use PATCH /status. If actual deletion is needed, implement specific logic.", id);
        
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build();
        
        
        
        
    }
}