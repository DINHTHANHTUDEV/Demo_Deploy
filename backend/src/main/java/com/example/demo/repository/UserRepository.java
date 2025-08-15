
package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; 
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer>, JpaSpecificationExecutor<User> { 
    Optional<User> findByUsername(String username);

    Boolean existsByUsername(String username);

    
    @Query("SELECT u FROM User u WHERE u.role = 'CUSTOMER' " +
            
            
            "AND (:keyword IS NULL OR lower(u.username) LIKE :keyword OR lower(u.fullName) LIKE :keyword) " +
            "AND (:tier IS NULL OR u.tier = :tier) " +
            "AND (:isActive IS NULL OR u.isActive = :isActive)")
    Page<User> findCustomers(
            @Param("keyword") String keyword, 
            @Param("tier") String tier,
            @Param("isActive") Boolean isActive,
            Pageable pageable
    ); 

    
    
    Optional<User> findByIdAndRole(Integer userId, String role); 
}