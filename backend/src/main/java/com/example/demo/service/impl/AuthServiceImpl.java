
package com.example.demo.service.impl; 

import com.example.demo.dto.auth.RegisterRequestDTO;
import com.example.demo.entity.User;
import com.example.demo.exception.BadRequestException;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AuthService; 
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service 
@RequiredArgsConstructor 
public class AuthServiceImpl implements AuthService { 

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class); 

    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; 

    @Override 
    @Transactional 
    public User registerUser(RegisterRequestDTO registerRequest) {
        logger.info("Attempting to register user with username: {}", registerRequest.getUsername());

        
        if (registerRequest == null || registerRequest.getUsername() == null || registerRequest.getPassword() == null || registerRequest.getFullName() == null ||
                registerRequest.getUsername().isBlank() || registerRequest.getPassword().isBlank() || registerRequest.getFullName().isBlank()) {
            throw new BadRequestException("Thông tin đăng ký không được để trống (Username, Password, FullName).");
        }


        
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            logger.warn("Registration failed: Username '{}' already exists.", registerRequest.getUsername());
            throw new BadRequestException("Tên đăng nhập này đã được sử dụng.");
        }


        
        User newUser = new User();
        newUser.setUsername(registerRequest.getUsername().trim()); 
        
        newUser.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        newUser.setFullName(registerRequest.getFullName().trim()); 
        

        
        
        newUser.setRole("CUSTOMER");

        
        newUser.setIsActive(true); 
        

        
        try {
            User savedUser = userRepository.save(newUser);
            logger.info("User '{}' registered successfully with ID: {}", savedUser.getUsername(), savedUser.getId());
            return savedUser;
        } catch (Exception e) {
            
            logger.error("Error saving new user '{}' to database.", newUser.getUsername(), e);
            
            throw new RuntimeException("Đã xảy ra lỗi trong quá trình đăng ký. Vui lòng thử lại.", e);
        }
    }
}