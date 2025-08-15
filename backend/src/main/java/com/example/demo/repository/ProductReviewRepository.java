package com.example.demo.repository;

import com.example.demo.entity.ProductReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {

    
    
    Page<ProductReview> findByProductIdAndIsApprovedTrue(Integer productId, Pageable pageable);

    
    boolean existsByProductIdAndUserId(Integer productId, Integer userId);

    
    

    
    
}