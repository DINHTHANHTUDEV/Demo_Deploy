
package com.example.demo.dto.cart;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDTO {
    private Integer productId;
    private String productName;
    private String slug; 
    private String imageUrl; 
    private Integer quantity;
    private BigDecimal price; 
    private BigDecimal lineTotal; 
}