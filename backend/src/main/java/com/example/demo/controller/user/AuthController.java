package com.example.demo.controller.user;

import com.example.demo.config.JwtTokenProvider;
import com.example.demo.dto.auth.AuthResponseDTO;
import com.example.demo.dto.auth.LoginRequestDTO;
import com.example.demo.dto.auth.RegisterRequestDTO;
import com.example.demo.entity.User;
import com.example.demo.exception.BadRequestException;
import com.example.demo.service.AuthService;
import jakarta.validation.Valid; 
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException; 
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException; 
import org.springframework.security.core.GrantedAuthority; 
import org.springframework.security.core.context.SecurityContextHolder; 
import org.springframework.security.core.userdetails.UserDetails; 
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth") 
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager; 
    private final JwtTokenProvider tokenProvider; 
    private final AuthService authService; 

    
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequestDTO loginRequest) {
        try {
            
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            
            
            SecurityContextHolder.getContext().setAuthentication(authentication);

            
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            
            String role = userDetails.getAuthorities().stream()
                    .findFirst() 
                    .map(GrantedAuthority::getAuthority) 
                    .orElse("ROLE_USER"); 

            
            String jwt = tokenProvider.generateToken(authentication);
            

            
            AuthResponseDTO authResponse = new AuthResponseDTO(jwt, "Bearer", username, role);
            return ResponseEntity.ok(authResponse);

        } catch (BadCredentialsException ex) {
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED) 
                    .body("Error: Invalid username or password!");
        } catch (AuthenticationException ex) {
            
            logger.error("Authentication failed: {}", ex.getMessage()); 
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Error: Authentication failed. " + ex.getMessage());
        } catch (Exception ex) {
            
            logger.error("An unexpected error occurred during login: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: An internal server error occurred.");
        }
    }

    
    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(AuthController.class);
    
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequestDTO registerRequest) {
        try {
            User result = authService.registerUser(registerRequest);

            
            
            
            

            
            
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "User registered successfully!"));


        } catch (BadRequestException ex) { 
            logger.warn("Registration failed for {}: {}", registerRequest.getUsername(), ex.getMessage());
            
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            logger.error("An unexpected error occurred during registration: {}", ex.getMessage(), ex); 
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An internal server error occurred during registration."));
        }
    }

}