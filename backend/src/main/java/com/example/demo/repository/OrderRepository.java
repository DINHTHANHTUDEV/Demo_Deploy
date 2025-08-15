
package com.example.demo.repository;

import com.example.demo.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; 
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Repository
public interface OrderRepository extends JpaRepository<Order, Integer>, JpaSpecificationExecutor<Order> { 

    
    
    

    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate")
    long countOrdersBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate")
    BigDecimal sumTotalAmountBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    
    @Query("SELECT oi.product.name, SUM(oi.quantity) as totalQuantity " +
            "FROM OrderItem oi JOIN oi.order o " +
            "WHERE o.orderDate BETWEEN :startDate AND :endDate " +
            "AND oi.product IS NOT NULL " + 
            "GROUP BY oi.product.name " +
            "ORDER BY totalQuantity DESC")
    List<Object[]> findTopSellingProductsBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);

    
    @Query("SELECT CAST(o.orderDate AS DATE) as orderDay, SUM(o.totalAmount) as dailyRevenue " +
            "FROM Order o " +
            "WHERE o.orderDate BETWEEN :startDateTime AND :endDateTime AND o.status = 'COMPLETED' " + 
            "GROUP BY CAST(o.orderDate AS DATE) " +
            "ORDER BY orderDay ASC")
    List<Object[]> findDailyRevenueBetweenDates(
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime
    );

    
    
    

    
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product"})
    Page<Order> findByUserIdOrderByOrderDateDesc(Integer userId, Pageable pageable);

    
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "user", "shippingMethod", "promotion"})
    Optional<Order> findByIdAndUserId(Integer orderId, Integer userId);

    
    
    

    
    @Override
    @EntityGraph(attributePaths = {
            "orderItems", "orderItems.product", 
            "user",                             
            "shippingMethod",                   
            "promotion",                        
            "shippingAddress"                   
            
    })
    Optional<Order> findById(Integer orderId);

    
    
    
    
    
    
    

}