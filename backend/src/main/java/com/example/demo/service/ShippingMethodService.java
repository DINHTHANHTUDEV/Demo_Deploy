package com.example.demo.service;

import com.example.demo.dto.shipping.ShippingMethodDTO;
import org.springframework.data.domain.Page; 
import org.springframework.data.domain.Pageable; 
import java.util.List;

public interface ShippingMethodService {
    
    List<ShippingMethodDTO> getActiveShippingMethods();

    
    Page<ShippingMethodDTO> getAllShippingMethodsAdmin(Pageable pageable);
    ShippingMethodDTO getShippingMethodByIdAdmin(Integer id);
    ShippingMethodDTO createShippingMethod(ShippingMethodDTO dto);
    ShippingMethodDTO updateShippingMethod(Integer id, ShippingMethodDTO dto);
    void deleteShippingMethod(Integer id); 
}