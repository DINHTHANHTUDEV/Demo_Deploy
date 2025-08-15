package com.example.demo.controller.admin;

import com.example.demo.dto.shipping.ShippingMethodDTO;
import com.example.demo.service.ShippingMethodService;
import jakarta.validation.Valid; 
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/shipping-methods") 
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')") 
public class AdminShippingMethodController {

    private final ShippingMethodService shippingMethodService;

    
    @GetMapping
    public ResponseEntity<Page<ShippingMethodDTO>> getAllShippingMethods(
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<ShippingMethodDTO> methodPage = shippingMethodService.getAllShippingMethodsAdmin(pageable);
        return ResponseEntity.ok(methodPage);
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<ShippingMethodDTO> getShippingMethodById(@PathVariable Integer id) {
        ShippingMethodDTO method = shippingMethodService.getShippingMethodByIdAdmin(id);
        return ResponseEntity.ok(method);
    }

    
    @PostMapping
    public ResponseEntity<ShippingMethodDTO> createShippingMethod(
            @Valid @RequestBody ShippingMethodDTO dto) { 
        ShippingMethodDTO createdMethod = shippingMethodService.createShippingMethod(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMethod);
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<ShippingMethodDTO> updateShippingMethod(
            @PathVariable Integer id,
            @Valid @RequestBody ShippingMethodDTO dto) { 
        ShippingMethodDTO updatedMethod = shippingMethodService.updateShippingMethod(id, dto);
        return ResponseEntity.ok(updatedMethod);
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShippingMethod(@PathVariable Integer id) {
        shippingMethodService.deleteShippingMethod(id);
        return ResponseEntity.noContent().build(); 
    }
}