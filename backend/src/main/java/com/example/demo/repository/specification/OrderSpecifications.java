
package com.example.demo.repository.specification;

import com.example.demo.entity.Order;
import com.example.demo.entity.User; 
import jakarta.persistence.criteria.*; 
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class OrderSpecifications {

    public static Specification<Order> filterByAdminCriteria(
            String keyword, String status, LocalDate startDate, LocalDate endDate) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            Join<Order, User> userJoin = root.join("user", JoinType.LEFT);

            
            if (StringUtils.hasText(keyword)) {
                String keywordLower = "%" + keyword.toLowerCase() + "%";
                
                Predicate idPredicate = null;
                try {
                    Integer orderId = Integer.parseInt(keyword);
                    idPredicate = criteriaBuilder.equal(root.get("id"), orderId);
                } catch (NumberFormatException e) {
                    
                }

                
                Predicate userUsernameLike = criteriaBuilder.like(criteriaBuilder.lower(userJoin.get("username")), keywordLower);
                Predicate userFullNameLike = criteriaBuilder.like(criteriaBuilder.lower(userJoin.get("fullName")), keywordLower);
                Predicate guestEmailLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("guestEmail")), keywordLower);
                Predicate recipientNameLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("shippingRecipientName")), keywordLower);
                Predicate recipientPhoneLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("shippingRecipientPhone")), keywordLower); 

                Predicate textSearchPredicate = criteriaBuilder.or(
                        userUsernameLike, userFullNameLike, guestEmailLike, recipientNameLike, recipientPhoneLike
                );

                
                if (idPredicate != null) {
                    predicates.add(criteriaBuilder.or(idPredicate, textSearchPredicate));
                } else {
                    predicates.add(textSearchPredicate);
                }
            }

            
            if (StringUtils.hasText(status)) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.upper(root.get("status")), status.toUpperCase()));
            }

            
            if (startDate != null) {
                LocalDateTime startDateTime = startDate.atStartOfDay();
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("orderDate"), startDateTime));
            }
            if (endDate != null) {
                LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("orderDate"), endDateTime));
            }


            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}