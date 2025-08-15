
package com.example.demo.service;

import com.example.demo.dto.product.ProductCreateUpdateDTO;
import com.example.demo.dto.product.ProductDetailDTO;
import com.example.demo.dto.product.ProductSummaryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;


public interface ProductService {

    

    
    Page<ProductSummaryDTO> findUserProducts(
            String keyword,
            Integer categoryId,
            List<Integer> categoryIds,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String material,
            Pageable pageable);

    
    ProductDetailDTO findProductBySlug(String slug);

    

    
    Page<ProductDetailDTO> findAdminProducts(
            String keyword,
            Integer categoryId,
            Boolean isActive,
            Pageable pageable);

    
    ProductDetailDTO createProduct(ProductCreateUpdateDTO dto);

    
    ProductDetailDTO updateProduct(Integer productId, ProductCreateUpdateDTO dto);

    
    ProductDetailDTO getProductByIdForAdmin(Integer productId);

    
    ProductDetailDTO setProductStatus(Integer productId, boolean isActive);

}