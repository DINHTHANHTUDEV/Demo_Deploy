
package com.example.demo.service;

import com.example.demo.dto.admin.AdminUserDetailDTO;
import com.example.demo.dto.admin.AdminUserListDTO;
import com.example.demo.entity.User; 
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import com.example.demo.dto.user.UserProfileDTO;
import com.example.demo.dto.user.UpdateUserProfileDTO;
import com.example.demo.dto.user.ChangePasswordDTO;

public interface UserService { 

    
    Page<AdminUserListDTO> getCustomerList(String keyword, String tier, Boolean isActive, Pageable pageable);
    AdminUserDetailDTO getCustomerDetail(Integer userId);
    User updateCustomerTier(Integer userId, String newTier);
    User updateCustomerStatus(Integer userId, boolean isActive);
    void updateTotalSpentAndTier(Integer userId, java.math.BigDecimal orderAmount);

    
    
    UserProfileDTO getCurrentUserProfile(String username);

    
    UserProfileDTO updateUserProfile(String username, UpdateUserProfileDTO dto);

    
    void changePassword(String username, ChangePasswordDTO dto);

    
    AdminUserListDTO mapToAdminUserListDTO(User user); 
}