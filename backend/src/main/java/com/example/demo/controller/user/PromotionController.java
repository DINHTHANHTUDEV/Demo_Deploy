
package com.example.demo.controller.user;

import com.example.demo.dto.admin.ApplyPromotionRequestDTO;
import com.example.demo.dto.promotion.AppliedPromotionDTO;
import com.example.demo.service.PromotionService;
import jakarta.servlet.http.HttpServletRequest; 
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger; 
import org.slf4j.LoggerFactory; 
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication; 
import org.springframework.security.core.context.SecurityContextHolder; 
import org.springframework.util.StringUtils; 
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;




@RestController
@RequestMapping("/api/promotions") 
@RequiredArgsConstructor
public class PromotionController {

    private static final Logger logger = LoggerFactory.getLogger(PromotionController.class);
    private final PromotionService promotionService;
    private static final String CART_SESSION_HEADER = "X-Cart-Session-Id"; 

    
    @PostMapping("/apply")
    public ResponseEntity<AppliedPromotionDTO> applyPromotion(
            @Valid @RequestBody ApplyPromotionRequestDTO request,
            HttpServletRequest httpRequest) { 

        
        String username = null;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getPrincipal())) {
            username = authentication.getName();
            logger.debug("Apply promotion request from authenticated user: {}", username);
        }

        
        String cartSessionId = httpRequest.getHeader(CART_SESSION_HEADER);
        if (!StringUtils.hasText(cartSessionId) && username == null) {
            logger.warn("Apply promotion request missing User authentication and Cart Session ID.");
            
            AppliedPromotionDTO errorResult = new AppliedPromotionDTO(false, "Không thể xác định giỏ hàng của bạn.", null, BigDecimal.ZERO, BigDecimal.ZERO, null);
            return ResponseEntity.badRequest().body(errorResult);
        }
        logger.debug("Apply promotion request with Session ID: {}", cartSessionId);


        
        
        AppliedPromotionDTO result = promotionService.validateAndCalculateDiscount(
                request.getCode(),
                username,       
                cartSessionId   
        );

        
        if (result.isSuccess()) {
            return ResponseEntity.ok(result);
        } else {
            
            return ResponseEntity.badRequest().body(result);
        }
    }
}