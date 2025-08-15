
package com.example.demo.service.impl;

import com.example.demo.dto.category.CategoryDTO;
import com.example.demo.dto.product.ProductCreateUpdateDTO;
import com.example.demo.dto.product.ProductDetailDTO;
import com.example.demo.dto.product.ProductSummaryDTO;
import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.specification.ProductSpecifications; 
import com.example.demo.service.ProductService;
import com.github.slugify.Slugify;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service 
@RequiredArgsConstructor 
@Transactional 
public class ProductServiceImpl implements ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository; 
    private static final Slugify slugify = Slugify.builder().build(); 

    

    
    @Override
    @Transactional(readOnly = true) 
    public Page<ProductSummaryDTO> findUserProducts(
            String keyword, Integer categoryId, List<Integer> categoryIds,
            BigDecimal minPrice, BigDecimal maxPrice, String material,
            Pageable pageable) {

        logger.debug("Finding user products with filters - Keyword: '{}', CategoryId: {}, CategoryIds: {}, MinPrice: {}, MaxPrice: {}, Material: {}, Pageable: {}",
                keyword, categoryId, categoryIds, minPrice, maxPrice, material, pageable);

        
        
        Specification<Product> spec = ProductSpecifications.filterUserProducts(
                keyword, categoryId, categoryIds, minPrice, maxPrice, material
        );

        
        Page<Product> productPage = productRepository.findAll(spec, pageable);
        logger.debug("Found {} user products matching criteria.", productPage.getTotalElements());

        
        return productPage.map(this::mapToProductSummaryDTO);
    }

    
    @Override
    @Transactional(readOnly = true)
    public ProductDetailDTO findProductBySlug(String slug) {
        logger.debug("Finding active product by slug: {}", slug);
        Product product = productRepository.findBySlugAndIsActiveTrue(slug) 
                .orElseThrow(() -> new ResourceNotFoundException("Product", "slug", slug)); 
        
        return mapToProductDetailDTO(product);
    }

    

    
    @Override
    @Transactional(readOnly = true)
    public Page<ProductDetailDTO> findAdminProducts(
            String keyword, Integer categoryId, Boolean isActive, Pageable pageable) {
        logger.info("ADMIN: Fetching products with filters - Keyword: '{}', CategoryId: {}, IsActive: {}, Pageable: {}",
                keyword, categoryId, isActive, pageable);
        
        Specification<Product> spec = ProductSpecifications.filterAdminProducts(keyword, categoryId, isActive);
        Page<Product> productPage = productRepository.findAll(spec, pageable);
        logger.info("ADMIN: Found {} products matching criteria.", productPage.getTotalElements());
        
        return productPage.map(this::mapToProductDetailDTO);
    }

    
    @Override
    @Transactional
    public ProductDetailDTO createProduct(ProductCreateUpdateDTO dto) {
        logger.info("ADMIN: Creating new product with name: {}", dto.getName());
        
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", dto.getCategoryId()));
        
        String slug = generateUniqueSlug(dto.getName());
        
        Product product = new Product();
        BeanUtils.copyProperties(dto, product, "categoryId"); 
        product.setSlug(slug);
        product.setCategory(category);
        
        
        Product savedProduct = productRepository.save(product);
        logger.info("ADMIN: Product created successfully with ID: {}", savedProduct.getId());
        
        return mapToProductDetailDTO(savedProduct);
    }

    
    @Override
    @Transactional
    public ProductDetailDTO updateProduct(Integer productId, ProductCreateUpdateDTO dto) {
        logger.info("ADMIN: Updating product with ID: {}", productId);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        
        Category category = product.getCategory();
        if (!product.getCategory().getId().equals(dto.getCategoryId())) {
            category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", dto.getCategoryId()));
        }
        
        if (!product.getName().equalsIgnoreCase(dto.getName())) {
            String newSlug = generateUniqueSlug(dto.getName(), productId); 
            product.setSlug(newSlug);
        }
        
        BeanUtils.copyProperties(dto, product, "categoryId", "slug"); 
        product.setCategory(category);
        
        Product updatedProduct = productRepository.save(product);
        logger.info("ADMIN: Product ID {} updated successfully.", productId);
        
        return mapToProductDetailDTO(updatedProduct);
    }

    
    @Override
    @Transactional(readOnly = true)
    public ProductDetailDTO getProductByIdForAdmin(Integer productId) {
        logger.info("ADMIN: Fetching product detail (any status) for ID: {}", productId);
        Product product = productRepository.findById(productId) 
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        return mapToProductDetailDTO(product);
    }

    
    @Override
    @Transactional
    public ProductDetailDTO setProductStatus(Integer productId, boolean isActive) {
        logger.info("ADMIN: Setting status for product ID: {} to {}", productId, isActive ? "Active" : "Inactive");
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        if (product.getIsActive() != isActive) {
            product.setIsActive(isActive);
            Product updatedProduct = productRepository.save(product);
            logger.info("Product ID {} status updated successfully to {}", productId, isActive);
            return mapToProductDetailDTO(updatedProduct);
        } else {
            logger.info("Product ID {} already has status isActive={}. No change needed.", productId, isActive);
            return mapToProductDetailDTO(product);
        }
    }


    

    
    private ProductDetailDTO mapToProductDetailDTO(Product product) {
        if (product == null) return null;
        ProductDetailDTO dto = new ProductDetailDTO();
        BeanUtils.copyProperties(product, dto, "category"); 
        dto.setIsActive(product.getIsActive()); 
        if (product.getCategory() != null) {
            dto.setCategory(mapToCategoryDTO(product.getCategory()));
        }
        return dto;
    }

    
    private CategoryDTO mapToCategoryDTO(Category category) {
        if (category == null) return null;
        CategoryDTO dto = new CategoryDTO();
        BeanUtils.copyProperties(category, dto);
        return dto;
    }

    
    private ProductSummaryDTO mapToProductSummaryDTO(Product product) {
        if (product == null) return null;
        ProductSummaryDTO dto = new ProductSummaryDTO();
        
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setSlug(product.getSlug());
        dto.setPrice(product.getPrice());
        dto.setImageUrl(product.getImageUrl());
        dto.setStock(product.getStock());
        
        return dto;
    }

    
    private String generateUniqueSlug(String name) {
        return generateUniqueSlug(name, null); 
    }

    
    private String generateUniqueSlug(String name, Integer currentProductId) {
        String baseSlug = slugify.slugify(name);
        if (baseSlug.isEmpty()) {
            baseSlug = "san-pham"; 
        }
        String finalSlug = baseSlug;
        int counter = 1;
        while (true) {
            Optional<Product> existingProduct = productRepository.findBySlug(finalSlug);
            
            if (existingProduct.isEmpty() || (currentProductId != null && existingProduct.get().getId().equals(currentProductId))) {
                break; 
            }
            
            finalSlug = baseSlug + "-" + counter++;
            if (counter > 100) { 
                logger.error("Could not generate unique slug for name '{}' after 100 attempts. Base slug: '{}'", name, baseSlug);
                throw new IllegalStateException("Không thể tạo slug duy nhất cho sản phẩm.");
            }
        }
        logger.trace("Generated slug '{}' for name '{}'", finalSlug, name);
        return finalSlug;
    }
}