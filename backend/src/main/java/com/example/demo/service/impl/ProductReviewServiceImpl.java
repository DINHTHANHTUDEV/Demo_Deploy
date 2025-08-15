
package com.example.demo.service.impl;

import com.example.demo.dto.review.CreateReviewRequestDTO;
import com.example.demo.dto.review.ProductReviewDTO;
import com.example.demo.entity.Product;
import com.example.demo.entity.ProductReview;
import com.example.demo.entity.User;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.ProductReviewRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.ProductReviewService; 
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductReviewServiceImpl implements ProductReviewService {

    private static final Logger logger = LoggerFactory.getLogger(ProductReviewServiceImpl.class);

    private final ProductReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<ProductReviewDTO> getApprovedReviewsByProductId(Integer productId, Pageable pageable) {
        logger.info("Fetching approved reviews for product ID: {} with pageable: {}", productId, pageable);
        
        Page<ProductReview> reviewPage = reviewRepository.findByProductIdAndIsApprovedTrue(productId, pageable);
        logger.debug("Found {} approved reviews for product ID: {} on page {}", reviewPage.getNumberOfElements(), productId, pageable.getPageNumber());
        
        return reviewPage.map(this::mapToProductReviewDTO); 
    }

    @Override
    public ProductReviewDTO createReview(Integer productId, CreateReviewRequestDTO request, String username) {
        logger.info("User '{}' attempting to create review for product ID: {}", username, productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> {
                    logger.warn("Product not found with ID: {} during review creation attempt by user '{}'.", productId, username);
                    return new ResourceNotFoundException("Sản phẩm", "id", productId);
                });

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.error("Authenticated user '{}' not found in repository during review creation.", username);
                    return new ResourceNotFoundException("Người dùng", "username", username);
                });

        if (reviewRepository.existsByProductIdAndUserId(productId, user.getId())) {
            logger.warn("User '{}' (ID: {}) already reviewed product ID: {}. Denying creation.", username, user.getId(), productId);
            throw new BadRequestException("Bạn đã đánh giá sản phẩm này rồi.");
        }

        

        ProductReview newReview = new ProductReview();
        newReview.setProduct(product);
        newReview.setUser(user);
        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new BadRequestException("Điểm đánh giá phải từ 1 đến 5.");
        }
        newReview.setRating(request.getRating());
        newReview.setComment(request.getComment() != null ? request.getComment().trim() : null);
        

        ProductReview savedReview = reviewRepository.save(newReview);
        logger.info("Review created successfully with ID: {} by user '{}' (ID: {}) for product ID: {}",
                savedReview.getId(), username, user.getId(), productId);

        

        return mapToProductReviewDTO(savedReview); 
    }

    

    
    private ProductReviewDTO mapToProductReviewDTO(ProductReview review) {
        if (review == null) {
            return null;
        }
        ProductReviewDTO dto = new ProductReviewDTO();
        dto.setId(review.getId());
        if (review.getProduct() != null) {
            dto.setProductId(review.getProduct().getId());
        }
        if (review.getUser() != null) {
            dto.setUsername(review.getUser().getUsername());
            dto.setUserFullName(review.getUser().getFullName()); 
        } else {
            dto.setUsername("Người dùng ẩn danh");
            dto.setUserFullName("Người dùng ẩn danh"); 
            logger.warn("Review ID {} has a null user associated.", review.getId());
        }
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setCreatedAt(review.getCreatedAt());
        

        return dto;
    }

    
    

}