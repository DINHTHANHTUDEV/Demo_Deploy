
package com.example.demo.controller.user;

import com.example.demo.dto.product.ProductDetailDTO;
import com.example.demo.dto.product.ProductSummaryDTO;
import com.example.demo.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort; 
import org.springframework.data.web.PageableDefault; 
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;


@RestController
@RequestMapping("/api/products") 
@RequiredArgsConstructor 
public class ProductController {

    private final ProductService productService;
    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    
    @GetMapping
    public ResponseEntity<Page<ProductSummaryDTO>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId, 
            @RequestParam(required = false) List<Integer> categoryIds, 
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String material,
            
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        logger.debug("GET /api/products - Received filters: keyword={}, categoryId={}, categoryIds={}, minPrice={}, maxPrice={}, material={}, pageable={}",
                keyword, categoryId, categoryIds, minPrice, maxPrice, material, pageable);

        
        Page<ProductSummaryDTO> productPage = productService.findUserProducts(
                keyword, categoryId, categoryIds, minPrice, maxPrice, material, pageable
        );

        
        return ResponseEntity.ok(productPage);
    }

    
    @GetMapping("/{slug}")
    public ResponseEntity<ProductDetailDTO> getProductBySlug(@PathVariable String slug) {
        logger.debug("GET /api/products/{}", slug);
        
        ProductDetailDTO product = productService.findProductBySlug(slug);
        return ResponseEntity.ok(product);
    }

    
}