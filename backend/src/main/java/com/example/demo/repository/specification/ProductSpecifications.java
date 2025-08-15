
package com.example.demo.repository.specification;

import com.example.demo.entity.Product;
import com.example.demo.entity.Category; 
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal; 
import java.util.ArrayList;
import java.util.List;

public class ProductSpecifications {

    
    public static Specification<Product> filterUserProducts(
            String keyword,
            Integer categoryId,      
            List<Integer> categoryIds, 
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String material) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            
            predicates.add(criteriaBuilder.isTrue(root.get("isActive")));
            

            
            if (StringUtils.hasText(keyword)) {
                String keywordLower = "%" + keyword.toLowerCase() + "%";
                Predicate nameLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), keywordLower);
                
                Predicate descriptionLike = criteriaBuilder.like(root.get("description"), "%" + keyword + "%");
                Predicate materialLikeSearch = criteriaBuilder.like(criteriaBuilder.lower(root.get("material")), keywordLower);
                predicates.add(criteriaBuilder.or(nameLike, descriptionLike, materialLikeSearch));
            }

            
            
            if (categoryId != null) {
                
                
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }
            
            else if (categoryIds != null && !categoryIds.isEmpty()) {
                
                predicates.add(root.get("category").get("id").in(categoryIds));
            }

            
            if (minPrice != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            
            if (StringUtils.hasText(material)) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.lower(root.get("material")), material.toLowerCase()));
            }

            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    
    public static Specification<Product> filterAdminProducts(
            String keyword, Integer categoryId, Boolean isActive) { 

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            
            if (StringUtils.hasText(keyword)) {
                String keywordLower = "%" + keyword.toLowerCase() + "%";
                Predicate nameLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), keywordLower);
                Predicate slugLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("slug")), keywordLower);
                Predicate descriptionLike = criteriaBuilder.like(root.get("description"), "%" + keyword + "%"); 
                Predicate materialLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("material")), keywordLower);
                predicates.add(criteriaBuilder.or(nameLike, slugLike, descriptionLike, materialLike));
            }

            
            if (categoryId != null) {
                
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }

            
            if (isActive != null) {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), isActive));
            }

            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}