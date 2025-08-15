
package com.example.demo.service.impl;

import com.example.demo.dto.order.*;
import com.example.demo.entity.*; 
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.UnauthorizedAccessException;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.specification.OrderSpecifications; 
import com.example.demo.service.OrderService;
import com.example.demo.service.UserService; 
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils; 

import java.math.BigDecimal;
import java.time.LocalDate; 
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service 
@RequiredArgsConstructor 
@Transactional 
public class OrderServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final UserService userService; 

    

    
    @Override
    @Transactional(readOnly = true)
    public OrderSummaryDTO getOrderSummaryForUser(Integer orderId, String username) {
        logger.debug("Fetching order summary for ID: {} and user: {}", orderId, username);
        User user = findUserByUsernameOrThrow(username);
        
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        
        
        
        

        return mapToOrderSummaryDTO(order);
    }

    
    @Override
    @Transactional(readOnly = true)
    public Page<OrderListDTO> getOrdersForUser(String username, Pageable pageable) {
        logger.info("Fetching orders for user: {} with pageable: {}", username, pageable);
        User user = findUserByUsernameOrThrow(username);

        
        
        
        Pageable pageRequestWithoutSort = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize()
                
        );
        

        
        Page<Order> orderPage = orderRepository.findByUserIdOrderByOrderDateDesc(user.getId(), pageRequestWithoutSort); 
        logger.debug("Found {} orders on page {} for user ID {}", orderPage.getNumberOfElements(), pageable.getPageNumber(), user.getId());

        return orderPage.map(this::mapToOrderListDTO);
    }

    
    @Override
    @Transactional(readOnly = true)
    public UserOrderDetailDTO getUserOrderDetail(Integer orderId, String username) {
        logger.debug("USER: Fetching detail for order ID: {} and user: {}", orderId, username);
        User user = findUserByUsernameOrThrow(username);
        
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        

        return mapToUserOrderDetailDTO(order);
    }

    

    
    @Override
    @Transactional(readOnly = true)
    public Page<AdminOrderListDTO> getAllOrders(String keyword, String status, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        logger.info("ADMIN: Fetching orders with filters - Keyword: '{}', Status: {}, StartDate: {}, EndDate: {}, Pageable: {}",
                keyword, status, startDate, endDate, pageable);

        
        Specification<Order> spec = OrderSpecifications.filterByAdminCriteria(keyword, status, startDate, endDate);

        
        
        
        Page<Order> orderPage = orderRepository.findAll(spec, pageable);

        logger.debug("ADMIN: Found {} total orders matching criteria.", orderPage.getTotalElements());
        
        return orderPage.map(this::mapToAdminOrderListDTO);
    }

    
    @Override
    @Transactional(readOnly = true)
    public AdminOrderDetailDTO getOrderDetailForAdmin(Integer orderId) {
        logger.info("ADMIN: Fetching detail for order ID: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        return mapToAdminOrderDetailDTO(order);
    }

    
    @Override
    @Transactional
    public Order updateOrderStatus(Integer orderId, String newStatus) {
        logger.info("ADMIN: Updating status for order ID: {} to '{}'", orderId, newStatus);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        String oldStatus = order.getStatus(); 

        
        if (!isValidStatusTransition(oldStatus, newStatus)) {
            logger.warn("ADMIN: Invalid status transition from {} to {} for order ID {}", oldStatus, newStatus, orderId);
            throw new BadRequestException("Không thể chuyển trạng thái đơn hàng từ '" + formatStatus(oldStatus) + "' sang '" + formatStatus(newStatus) + "'.");
        }

        
        order.setStatus(newStatus.toUpperCase()); 
        Order updatedOrder = orderRepository.save(order);
        logger.info("ADMIN: Order ID {} status updated successfully to {}", orderId, newStatus);

        
        
        if ("COMPLETED".equalsIgnoreCase(newStatus) && (oldStatus == null || !"COMPLETED".equalsIgnoreCase(oldStatus))) {
            if (updatedOrder.getUser() != null && updatedOrder.getTotalAmount() != null) {
                logger.info("Order ID {} completed. Updating total spent and tier for user ID: {}", orderId, updatedOrder.getUser().getId());
                
                try {
                    userService.updateTotalSpentAndTier(updatedOrder.getUser().getId(), updatedOrder.getTotalAmount());
                } catch (Exception e) {
                    
                    logger.error("Error updating total spent/tier for user ID {} after order {} completion: {}",
                            updatedOrder.getUser().getId(), orderId, e.getMessage(), e);
                }
            } else {
                logger.warn("Order ID {} completed but user or total amount is null. Skipping spending/tier update.", orderId);
            }
        }
        

        
        

        return updatedOrder; 
    }

    

    
    private User findUserByUsernameOrThrow(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    
    private OrderListDTO mapToOrderListDTO(Order order) {
        if (order == null) return null;
        OrderListDTO dto = new OrderListDTO();
        dto.setOrderId(order.getId());
        dto.setOrderDate(order.getOrderDate());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setPaymentMethod(order.getPaymentMethod());

        
        if (order.getOrderItems() != null) {
            dto.setItems(order.getOrderItems().stream()
                    .limit(3) 
                    .map(this::mapToOrderItemSummaryDTO)
                    .collect(Collectors.toList()));
        } else {
            logger.warn("Order ID {} has null OrderItems.", order.getId());
            dto.setItems(Collections.emptyList());
        }
        return dto;
    }

    
    private OrderItemSummaryDTO mapToOrderItemSummaryDTO(OrderItem item) {
        if (item == null) return null;
        OrderItemSummaryDTO itemDto = new OrderItemSummaryDTO();
        itemDto.setQuantity(item.getQuantity());
        itemDto.setPriceAtPurchase(item.getPriceAtPurchase());

        Product product = item.getProduct(); 
        if (product != null) {
            itemDto.setProductId(product.getId());
            itemDto.setProductName(product.getName());
            itemDto.setProductImageUrl(product.getImageUrl());
        } else {
            
            logger.warn("OrderItem ID {} references a null Product.", item.getId());
            itemDto.setProductId(null); 
            itemDto.setProductName("Sản phẩm không tồn tại");
            itemDto.setProductImageUrl(null); 
        }
        return itemDto;
    }

    
    private OrderSummaryDTO mapToOrderSummaryDTO(Order order) {
        if (order == null) return null;
        return OrderSummaryDTO.builder()
                .orderId(order.getId())
                .orderStatus(order.getStatus())
                .orderDate(order.getOrderDate())
                .finalAmount(order.getTotalAmount())
                .paymentMethod(order.getPaymentMethod())
                
                
                .build();
    }

    
    private AdminOrderListDTO mapToAdminOrderListDTO(Order order) {
        if (order == null) return null;
        AdminOrderListDTO dto = new AdminOrderListDTO();
        dto.setOrderId(order.getId());
        dto.setOrderDate(order.getOrderDate());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setPaymentMethod(order.getPaymentMethod());

        
        if (order.getUser() != null) {
            String name = StringUtils.hasText(order.getUser().getFullName()) ? order.getUser().getFullName() : order.getUser().getUsername();
            dto.setCustomerInfo(name + " (User)");
        } else if (StringUtils.hasText(order.getGuestEmail())) {
            String name = StringUtils.hasText(order.getShippingRecipientName()) ? order.getShippingRecipientName() : order.getGuestEmail();
            dto.setCustomerInfo(name + " (Guest)");
        } else {
            dto.setCustomerInfo(order.getShippingRecipientName() != null ? order.getShippingRecipientName() + " (Guest?)" : "N/A");
        }
        return dto;
    }

    
    private AdminOrderDetailDTO mapToAdminOrderDetailDTO(Order order) {
        if (order == null) return null;
        AdminOrderDetailDTO dto = new AdminOrderDetailDTO();

        
        dto.setOrderId(order.getId());
        dto.setOrderDate(order.getOrderDate());
        dto.setStatus(order.getStatus());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setOrderNote(order.getOrderNote());

        
        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getId());
            dto.setUsername(order.getUser().getUsername());
        }
        dto.setGuestEmail(order.getGuestEmail());

        
        dto.setShippingRecipientName(order.getShippingRecipientName());
        dto.setShippingRecipientPhone(order.getShippingRecipientPhone());
        dto.setShippingStreetAddress(order.getShippingStreetAddress());
        dto.setShippingWard(order.getShippingWard());
        dto.setShippingDistrict(order.getShippingDistrict());
        dto.setShippingCity(order.getShippingCity());

        
        if (order.getShippingMethod() != null) {
            dto.setShippingMethodName(order.getShippingMethod().getName());
        } else {
            dto.setShippingMethodName("N/A");
        }
        dto.setShippingCost(order.getShippingCost());

        
        if (order.getPromotion() != null) {
            dto.setPromotionCode(order.getPromotion().getCode());
        }
        dto.setDiscountAmount(order.getDiscountAmount());

        
        if (order.getOrderItems() != null) {
            dto.setItems(order.getOrderItems().stream()
                    .map(this::mapToOrderItemSummaryDTO)
                    .collect(Collectors.toList()));
            
            dto.setSubtotal(order.getOrderItems().stream()
                    .filter(item -> item.getPriceAtPurchase() != null && item.getQuantity() != null)
                    .map(item -> item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
        } else {
            dto.setItems(Collections.emptyList());
            dto.setSubtotal(BigDecimal.ZERO);
        }

        
        dto.setTotalAmount(order.getTotalAmount());

        

        return dto;
    }

    
    private UserOrderDetailDTO mapToUserOrderDetailDTO(Order order) {
        if (order == null) return null;
        UserOrderDetailDTO dto = new UserOrderDetailDTO();

        
        dto.setOrderId(order.getId());
        dto.setOrderDate(order.getOrderDate());
        dto.setStatus(order.getStatus());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setOrderNote(order.getOrderNote());

        dto.setShippingRecipientName(order.getShippingRecipientName());
        dto.setShippingRecipientPhone(order.getShippingRecipientPhone());
        dto.setShippingStreetAddress(order.getShippingStreetAddress());
        dto.setShippingWard(order.getShippingWard());
        dto.setShippingDistrict(order.getShippingDistrict());
        dto.setShippingCity(order.getShippingCity());

        if (order.getShippingMethod() != null) {
            dto.setShippingMethodName(order.getShippingMethod().getName());
        }
        dto.setShippingCost(order.getShippingCost());

        if (order.getPromotion() != null) {
            dto.setPromotionCode(order.getPromotion().getCode());
        }
        dto.setDiscountAmount(order.getDiscountAmount());

        if (order.getOrderItems() != null) {
            dto.setItems(order.getOrderItems().stream()
                    .map(this::mapToOrderItemSummaryDTO)
                    .collect(Collectors.toList()));
            dto.setSubtotal(order.getOrderItems().stream()
                    .filter(item -> item.getPriceAtPurchase() != null && item.getQuantity() != null)
                    .map(item -> item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
        } else {
            dto.setItems(Collections.emptyList());
            dto.setSubtotal(BigDecimal.ZERO);
        }
        dto.setTotalAmount(order.getTotalAmount());

        
        

        return dto;
    }


    
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        if (currentStatus == null || newStatus == null) return false;
        
        if (currentStatus.equalsIgnoreCase(newStatus)) return false; 

        
        
        switch (currentStatus.toUpperCase()) {
            case "PENDING": 
            case "PAYMENT_PENDING": 
                
                return List.of("PROCESSING", "CANCELLED").contains(newStatus.toUpperCase());
            case "PROCESSING": 
                
                return List.of("SHIPPING", "CANCELLED").contains(newStatus.toUpperCase());
            case "SHIPPING": 
                
                return List.of("COMPLETED", "CANCELLED").contains(newStatus.toUpperCase());
            case "COMPLETED": 
            case "CANCELLED": 
                
                return false;
            default:
                logger.warn("Encountered unknown current order status for transition check: {}", currentStatus);
                return false; 
        }
    }

    
    private String formatStatus(String status) {
        if (!StringUtils.hasText(status)) return "N/A";
        switch (status.toUpperCase()) {
            case "PENDING":
                return "Chờ xử lý";
            case "PROCESSING":
                return "Đang xử lý";
            case "SHIPPING":
                return "Đang giao";
            case "COMPLETED":
                return "Đã giao"; 
            case "CANCELLED":
                return "Đã hủy";
            case "PAYMENT_PENDING":
                return "Chờ thanh toán";
            default:
                return status;
        }
    }
}