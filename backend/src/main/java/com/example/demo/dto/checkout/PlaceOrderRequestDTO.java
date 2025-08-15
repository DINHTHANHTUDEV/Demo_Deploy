
package com.example.demo.dto.checkout;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PlaceOrderRequestDTO {

    
    private Long selectedShippingAddressId; 
    @Valid 
    private ShippingAddressInput shippingAddressInput; 

    
    @NotNull(message = "Shipping method ID is required")
    private Integer shippingMethodId;

    
    @NotBlank(message = "Payment method is required")
    private String paymentMethod; 

    
    
    private String appliedPromotionCode; 
    

    
    @Size(max = 500, message = "Order note cannot exceed 500 characters")
    private String orderNote;

    
    @Data
    public static class ShippingAddressInput {
        @NotBlank(message = "Recipient name is required")
        @Size(max = 150)
        private String recipientName;

        @NotBlank(message = "Recipient phone is required")
        @Size(max = 20)
        private String recipientPhone;

        
        @Email(message = "Invalid email format")
        @Size(max = 255)
        private String recipientEmail; 

        @NotBlank(message = "Street address is required")
        @Size(max = 500)
        private String streetAddress;

        @Size(max = 100)
        private String ward; 

        @NotBlank(message = "District is required")
        @Size(max = 100)
        private String district; 

        @NotBlank(message = "City is required")
        @Size(max = 100)
        private String city; 

        
    }

    
    @AssertTrue(message = "Shipping address information is required (select saved or enter new)")
    public boolean isShippingAddressProvided() {
        return selectedShippingAddressId != null || shippingAddressInput != null;
    }

    
    @AssertTrue(message = "Cannot select a saved address AND enter a new shipping address simultaneously")
    public boolean isOnlyOneAddressMethod() {
        return !(selectedShippingAddressId != null && shippingAddressInput != null);
    }

    
    
}