
package com.example.demo.repository.specification; 

import com.example.demo.entity.Promotion;
import jakarta.persistence.criteria.Predicate; 
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils; 

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List; 

public class PromotionSpecifications {

    public static Specification<Promotion> filterByAdminCriteria(
            String statusFilter, String targetTier) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            LocalDateTime now = LocalDateTime.now();

            
            if (StringUtils.hasText(statusFilter)) {
                switch (statusFilter.toUpperCase()) {
                    case "ACTIVE": 
                        predicates.add(criteriaBuilder.isTrue(root.get("isActive")));
                        predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("startDate"), now));
                        predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("endDate"), now));
                        break;
                    case "UPCOMING": 
                        predicates.add(criteriaBuilder.isTrue(root.get("isActive")));
                        predicates.add(criteriaBuilder.greaterThan(root.get("startDate"), now));
                        break;
                    case "EXPIRED": 
                        predicates.add(criteriaBuilder.lessThan(root.get("endDate"), now));
                        break;
                    case "INACTIVE": 
                        predicates.add(criteriaBuilder.isFalse(root.get("isActive")));
                        break;
                }
            }

            
            if (StringUtils.hasText(targetTier)) {
                
                
                Predicate tierContains = criteriaBuilder.like(root.get("targetTiers"), "%" + targetTier.toUpperCase() + "%");
                Predicate tierIsNull = criteriaBuilder.isNull(root.get("targetTiers"));
                
                

                
                predicates.add(tierContains);
                
            }

            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    
}