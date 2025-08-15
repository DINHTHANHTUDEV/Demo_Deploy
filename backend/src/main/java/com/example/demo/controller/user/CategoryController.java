package com.example.demo.controller.user;

import com.example.demo.dto.category.CategoryDTO;
import com.example.demo.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity; 
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController 
@RequestMapping("/api/categories") 
@RequiredArgsConstructor 
public class CategoryController {

    private final CategoryService categoryService;

    
    
    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {
        List<CategoryDTO> categories = categoryService.findAllCategories();
        return ResponseEntity.ok(categories); 
    }
    
    
    
    @GetMapping("/slug/{slug}") 
    public ResponseEntity<CategoryDTO> getCategoryBySlug(@PathVariable String slug) {
        
        
        
        CategoryDTO category = categoryService.findCategoryBySlug(slug);
        
        return ResponseEntity.ok(category);
    }
    
}