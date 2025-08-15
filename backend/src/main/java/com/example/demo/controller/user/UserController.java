
package com.example.demo.controller.user;

import com.example.demo.dto.user.ChangePasswordDTO;
import com.example.demo.dto.user.UpdateUserProfileDTO;
import com.example.demo.dto.user.UserProfileDTO;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication; 
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users") 
@RequiredArgsConstructor
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()") 
    public ResponseEntity<UserProfileDTO> getCurrentUserProfile(Authentication authentication) {
        String username = authentication.getName(); 
        logger.info("GET /api/users/me - Fetching profile for user: {}", username);
        UserProfileDTO userProfile = userService.getCurrentUserProfile(username);
        return ResponseEntity.ok(userProfile);
    }

    
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDTO> updateUserProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateUserProfileDTO dto) {
        String username = authentication.getName();
        logger.info("PUT /api/users/me - Updating profile for user: {}", username);
        UserProfileDTO updatedProfile = userService.updateUserProfile(username, dto);
        return ResponseEntity.ok(updatedProfile);
    }

    
    @PutMapping("/me/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordDTO dto) {
        String username = authentication.getName();
        logger.info("PUT /api/users/me/password - Attempting password change for user: {}", username);
        userService.changePassword(username, dto);
        logger.info("Password changed successfully for user: {}", username);
        return ResponseEntity.ok().build(); 
    }

    
    
}