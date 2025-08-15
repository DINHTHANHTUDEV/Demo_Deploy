
package com.example.demo.service;

import com.example.demo.dto.promotion.AppliedPromotionDTO;
import com.example.demo.dto.promotion.CreateUpdatePromotionDTO;
import com.example.demo.dto.promotion.PromotionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PromotionService {

    

    
    Page<PromotionDTO> getAdminPromotions(String statusFilter, String targetTier, Pageable pageable); 

    PromotionDTO getPromotionById(Integer id); 

    PromotionDTO createPromotion(CreateUpdatePromotionDTO dto);

    PromotionDTO updatePromotion(Integer id, CreateUpdatePromotionDTO dto);
    

    
    AppliedPromotionDTO validateAndCalculateDiscount(String code, String username, String cartSessionId); 

    void recordPromotionUsage(Integer promotionId);

    
    PromotionDTO setPromotionStatus(Integer id, boolean isActive); 


}