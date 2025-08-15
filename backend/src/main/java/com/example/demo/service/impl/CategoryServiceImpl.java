
package com.example.demo.service.impl; 

import com.example.demo.dto.category.CategoryDTO;
import com.example.demo.entity.Category;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.service.CategoryService; 
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger; 
import org.slf4j.LoggerFactory; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service 
@RequiredArgsConstructor 
@Transactional(readOnly = true) 
public class CategoryServiceImpl implements CategoryService { 

    
    private static final Logger logger = LoggerFactory.getLogger(CategoryServiceImpl.class);

    private final CategoryRepository categoryRepository; 

    @Override 
    public List<CategoryDTO> findAllCategories() {
        logger.debug("Fetching all categories."); 
        List<Category> categories = categoryRepository.findAll();
        logger.info("Found {} categories.", categories.size()); 
        return categories.stream()
                .map(this::mapToCategoryDTO) 
                .collect(Collectors.toList());
    }

    @Override 
    public CategoryDTO findCategoryBySlug(String slug) {
        logger.debug("Fetching category by slug: {}", slug); 
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> {
                    logger.warn("Category not found with slug: {}", slug); 
                    return new ResourceNotFoundException("Danh mục", "slug", slug);
                });
        logger.info("Found category ID: {} for slug: {}", category.getId(), slug); 
        return mapToCategoryDTO(category); 
    }


    
    

    
    private CategoryDTO mapToCategoryDTO(Category category) {
        if (category == null) {
            logger.warn("Attempted to map a null Category entity."); 
            return null;
        }
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setSlug(category.getSlug());
        
        return dto;
    }
}