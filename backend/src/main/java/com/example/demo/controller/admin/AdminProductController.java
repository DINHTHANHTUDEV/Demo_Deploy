package com.example.demo.controller.admin;

import com.example.demo.dto.product.ProductCreateUpdateDTO;
import com.example.demo.dto.product.ProductDetailDTO;
import com.example.demo.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/products")
@PreAuthorize("hasRole('ADMIN')") 
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private static final Logger logger = LoggerFactory.getLogger(AdminProductController.class); 

    
    @GetMapping 
    public ResponseEntity<Page<ProductDetailDTO>> getAllProducts(
            
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Boolean isActive,
            
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        logger.info("GET /api/admin/products - Fetching products with filters: keyword={}, categoryId={}, isActive={}, pageable={}",
                keyword, categoryId, isActive, pageable);

        
        Page<ProductDetailDTO> productPage = productService.findAdminProducts(keyword, categoryId, isActive, pageable);
        return ResponseEntity.ok(productPage);
    }
    
    @GetMapping("/{productId}")
    public ResponseEntity<ProductDetailDTO> getProductById(@PathVariable Integer productId) {
        ProductDetailDTO product = productService.getProductByIdForAdmin(productId);
        return ResponseEntity.ok(product);
    }

    
    @PostMapping
    public ResponseEntity<ProductDetailDTO> createProduct(
            @Valid @RequestBody ProductCreateUpdateDTO createDto) {
        ProductDetailDTO createdProduct = productService.createProduct(createDto);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    
    @PutMapping("/{productId}")
    public ResponseEntity<ProductDetailDTO> updateProduct(
            @PathVariable Integer productId,
            @Valid @RequestBody ProductCreateUpdateDTO updateDto) {
        ProductDetailDTO updatedProduct = productService.updateProduct(productId, updateDto);
        return ResponseEntity.ok(updatedProduct);
    }



    
    @PatchMapping("/{productId}/status") 
    public ResponseEntity<ProductDetailDTO> toggleProductStatus(
            @PathVariable Integer productId,
            @RequestBody Map<String, Boolean> payload) { 

        Boolean newStatus = payload.get("isActive"); 
        if (newStatus == null) {
            logger.warn("PATCH /api/admin/products/{}/status - Missing 'isActive' in request body.", productId);
            return ResponseEntity.badRequest().build();
        }

        logger.info("PATCH /api/admin/products/{}/status - Setting isActive to {}", productId, newStatus);
        
        ProductDetailDTO updatedProduct = productService.setProductStatus(productId, newStatus);
        return ResponseEntity.ok(updatedProduct);
    }

    
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer productId) {
        logger.warn("DELETE /api/admin/products/{} - Deactivating product via soft delete (use PATCH /status instead for clarity)", productId);
        
        productService.setProductStatus(productId, false); 
        return ResponseEntity.noContent().build(); 
    }

}