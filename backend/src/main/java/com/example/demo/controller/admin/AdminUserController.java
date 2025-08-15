
package com.example.demo.controller.admin;

import com.example.demo.dto.admin.AdminUserDetailDTO;
import com.example.demo.dto.admin.AdminUserListDTO;
import com.example.demo.entity.User;
import com.example.demo.service.UserService; 
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map; 

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')") 
public class AdminUserController {

    private final UserService userService; 

    
    @GetMapping
    public ResponseEntity<Page<AdminUserListDTO>> getCustomers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tier,
            @RequestParam(required = false) Boolean isActive,
            @PageableDefault(size = 15, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<AdminUserListDTO> customerPage = userService.getCustomerList(keyword, tier, isActive, pageable);
        return ResponseEntity.ok(customerPage);
    }

    
    @GetMapping("/{userId}")
    public ResponseEntity<AdminUserDetailDTO> getCustomerDetail(@PathVariable Integer userId) {
        AdminUserDetailDTO customerDetail = userService.getCustomerDetail(userId);
        return ResponseEntity.ok(customerDetail);
    }

    
    @PutMapping("/{userId}/tier")
    public ResponseEntity<AdminUserListDTO> updateCustomerTier(
            @PathVariable Integer userId,
            @Valid @RequestBody Map<String, String> payload) { 

        String newTier = payload.get("newTier");
        if (newTier == null || newTier.isBlank()) {
            return ResponseEntity.badRequest().build(); 
        }
        User updatedUser = userService.updateCustomerTier(userId, newTier);
        
        return ResponseEntity.ok(userService.mapToAdminUserListDTO(updatedUser)); 
    }

    
    @PutMapping("/{userId}/status")
    public ResponseEntity<AdminUserListDTO> updateCustomerStatus(
            @PathVariable Integer userId,
            @Valid @RequestBody Map<String, Boolean> payload) { 

        Boolean isActive = payload.get("isActive");
        if (isActive == null) {
            return ResponseEntity.badRequest().build();
        }
        User updatedUser = userService.updateCustomerStatus(userId, isActive);
        return ResponseEntity.ok(userService.mapToAdminUserListDTO(updatedUser));
    }

}