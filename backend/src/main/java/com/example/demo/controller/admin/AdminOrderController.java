package com.example.demo.controller.admin;

import com.example.demo.dto.order.AdminOrderDetailDTO;
import com.example.demo.dto.order.AdminOrderListDTO;
import com.example.demo.dto.order.UpdateOrderStatusDTO;
import com.example.demo.entity.Order; 
import com.example.demo.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/orders") 
@PreAuthorize("hasRole('ADMIN')") 
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;
    private static final Logger logger = LoggerFactory.getLogger(AdminOrderController.class);

    
    @GetMapping
    public ResponseEntity<Page<AdminOrderListDTO>> getAllOrders(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @PageableDefault(size = 15, sort = "orderDate", direction = Sort.Direction.DESC) Pageable pageable) {

        logger.info("GET /api/admin/orders - Fetching orders with filters: keyword='{}', status='{}', startDate={}, endDate={}, pageable={}",
                keyword, status, startDate, endDate, pageable);

        
        Page<AdminOrderListDTO> orderPage = orderService.getAllOrders(keyword, status, startDate, endDate, pageable);

        
        return ResponseEntity.ok(orderPage);
    }

    
    @GetMapping("/{orderId}")
    public ResponseEntity<AdminOrderDetailDTO> getOrderDetail(@PathVariable Integer orderId) {
        logger.info("GET /api/admin/orders/{} - Fetching order details", orderId);
        AdminOrderDetailDTO orderDetail = orderService.getOrderDetailForAdmin(orderId);
        return ResponseEntity.ok(orderDetail);
    }

    
    @PutMapping("/{orderId}/status") 
    public ResponseEntity<AdminOrderDetailDTO> updateOrderStatus(
            @PathVariable Integer orderId,
            @Valid @RequestBody UpdateOrderStatusDTO statusUpdate) {

        logger.info("PUT /api/admin/orders/{}/status - Updating status to '{}'", orderId, statusUpdate.getNewStatus());

        
        
        Order updatedOrder = orderService.updateOrderStatus(orderId, statusUpdate.getNewStatus());

        
        
        AdminOrderDetailDTO updatedOrderDetailDTO = orderService.getOrderDetailForAdmin(updatedOrder.getId());

        logger.info("PUT /api/admin/orders/{}/status - Status updated successfully", orderId);

        
        return ResponseEntity.ok(updatedOrderDetailDTO);
    }
}