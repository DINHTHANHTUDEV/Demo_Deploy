package com.example.demo.controller.user;

import com.example.demo.dto.checkout.CheckoutInfoDTO;
import com.example.demo.dto.order.OrderSummaryDTO;
import com.example.demo.dto.checkout.PlaceOrderRequestDTO;
import com.example.demo.service.CheckoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    
    
    
    @GetMapping("/info")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CheckoutInfoDTO> getCheckoutInfo(Authentication authentication) {
        String username = authentication.getName();
        CheckoutInfoDTO checkoutInfo = checkoutService.getCheckoutInfo(username);
        return ResponseEntity.ok(checkoutInfo);
    }


    
    
    @PostMapping("/place-order")
    
    
    public ResponseEntity<OrderSummaryDTO> placeOrder(
            @Valid @RequestBody PlaceOrderRequestDTO request,
            Authentication authentication) { 

        String username = (authentication != null && authentication.isAuthenticated()) ? authentication.getName() : null;
        OrderSummaryDTO orderSummary = checkoutService.placeOrder(request, username);

        
        return ResponseEntity.status(HttpStatus.CREATED).body(orderSummary);
    }

    
    
}