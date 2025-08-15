
package com.example.demo.controller.user;

import com.example.demo.dto.order.OrderListDTO;
import com.example.demo.dto.order.OrderSummaryDTO;
import com.example.demo.dto.order.UserOrderDetailDTO; 
import com.example.demo.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders") 
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    
    @GetMapping
    @PreAuthorize("isAuthenticated()") 
    public ResponseEntity<Page<OrderListDTO>> getUserOrders(
            Authentication authentication,
            @PageableDefault(size = 10, sort = "orderDate", direction = Sort.Direction.DESC) Pageable pageable) {
        String username = authentication.getName();
        Page<OrderListDTO> orderPage = orderService.getOrdersForUser(username, pageable);
        return ResponseEntity.ok(orderPage);
    }

    
    @GetMapping("/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserOrderDetailDTO> getUserOrderDetail(
            @PathVariable Integer orderId,
            Authentication authentication) {
        String username = authentication.getName();
        
        UserOrderDetailDTO orderDetail = orderService.getUserOrderDetail(orderId, username);
        return ResponseEntity.ok(orderDetail);
    }

    
    @GetMapping("/{orderId}/summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderSummaryDTO> getOrderSummary(
            @PathVariable Integer orderId,
            Authentication authentication) {
        String username = authentication.getName();
        OrderSummaryDTO summary = orderService.getOrderSummaryForUser(orderId, username);
        return ResponseEntity.ok(summary);
    }

    
    
    
    
    
    
}