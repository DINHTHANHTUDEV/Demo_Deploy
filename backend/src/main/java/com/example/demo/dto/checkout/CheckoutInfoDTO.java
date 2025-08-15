package com.example.demo.dto.checkout;

import com.example.demo.dto.shipping.ShippingMethodDTO;
import com.example.demo.dto.user.AddressDTO;
import lombok.Data;
import java.util.List;

@Data
public class CheckoutInfoDTO {
    private List<AddressDTO> savedAddresses; 
    private AddressDTO defaultShippingAddress; 
    private List<ShippingMethodDTO> availableShippingMethods; 
    
}