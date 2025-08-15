package com.example.demo.controller.user;

import com.example.demo.dto.shipping.ShippingMethodDTO;
import com.example.demo.service.ShippingMethodService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/shipping-methods")
@RequiredArgsConstructor
public class ShippingMethodController {

    private final ShippingMethodService shippingMethodService;

    
    @GetMapping("/active")
    public ResponseEntity<List<ShippingMethodDTO>> getActiveMethods() {
        List<ShippingMethodDTO> methods = shippingMethodService.getActiveShippingMethods();
        return ResponseEntity.ok(methods);
    }

    
    
}