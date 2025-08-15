
package com.example.demo.dto.cart;

import lombok.Data;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class CartDTO {
    private Long cartId; 
    private List<CartItemDTO> items = new ArrayList<>();
    private Integer totalItems; 
    private BigDecimal subtotal; 

    public CartDTO(Long cartId) {
        this.cartId = cartId;
        this.totalItems = 0;
        this.subtotal = BigDecimal.ZERO;
    }

    
    public void calculateTotals() {
        this.totalItems = items.stream().mapToInt(CartItemDTO::getQuantity).sum();
        this.subtotal = items.stream()
                .map(CartItemDTO::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}