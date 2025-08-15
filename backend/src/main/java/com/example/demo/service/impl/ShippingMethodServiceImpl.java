package com.example.demo.service.impl;

import com.example.demo.dto.shipping.ShippingMethodDTO;
import com.example.demo.entity.ShippingMethod;
import com.example.demo.exception.ResourceNotFoundException; 
import com.example.demo.repository.ShippingMethodRepository;
import com.example.demo.service.ShippingMethodService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger; 
import org.slf4j.LoggerFactory; 
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataIntegrityViolationException; 
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional 
public class ShippingMethodServiceImpl implements ShippingMethodService {

    private static final Logger logger = LoggerFactory.getLogger(ShippingMethodServiceImpl.class);
    private final ShippingMethodRepository shippingMethodRepository;

    
    @Override
    @Transactional(readOnly = true)
    public List<ShippingMethodDTO> getActiveShippingMethods() {
        logger.debug("Fetching active shipping methods for user.");
        List<ShippingMethod> methods = shippingMethodRepository.findByIsActiveTrue();
        return methods.stream()
                .map(this::mapToShippingMethodDTO)
                .collect(Collectors.toList());
    }

    
    @Override
    @Transactional(readOnly = true)
    public Page<ShippingMethodDTO> getAllShippingMethodsAdmin(Pageable pageable) {
        logger.info("ADMIN: Fetching all shipping methods with pageable: {}", pageable);
        Page<ShippingMethod> methodsPage = shippingMethodRepository.findAll(pageable);
        return methodsPage.map(this::mapToShippingMethodDTO); 
    }

    @Override
    @Transactional(readOnly = true)
    public ShippingMethodDTO getShippingMethodByIdAdmin(Integer id) {
        logger.info("ADMIN: Fetching shipping method by ID: {}", id);
        ShippingMethod method = findShippingMethodByIdOrThrow(id);
        return mapToShippingMethodDTO(method);
    }

    @Override
    @Transactional
    public ShippingMethodDTO createShippingMethod(ShippingMethodDTO dto) {
        logger.info("ADMIN: Creating new shipping method with name: {}", dto.getName());
        
        if (shippingMethodRepository.findByNameIgnoreCase(dto.getName()).isPresent()) {
            throw new DataIntegrityViolationException("Shipping method name '" + dto.getName() + "' already exists.");
        }

        ShippingMethod newMethod = new ShippingMethod();
        BeanUtils.copyProperties(dto, newMethod, "id", "estimatedDelivery"); 
        ShippingMethod savedMethod = shippingMethodRepository.save(newMethod);
        logger.info("ADMIN: Shipping method created successfully with ID: {}", savedMethod.getId());
        return mapToShippingMethodDTO(savedMethod);
    }

    @Override
    @Transactional
    public ShippingMethodDTO updateShippingMethod(Integer id, ShippingMethodDTO dto) {
        logger.info("ADMIN: Updating shipping method with ID: {}", id);
        ShippingMethod existingMethod = findShippingMethodByIdOrThrow(id);

        
        if (!existingMethod.getName().equalsIgnoreCase(dto.getName())) {
            shippingMethodRepository.findByNameIgnoreCase(dto.getName()).ifPresent(conflict -> {
                if (!conflict.getId().equals(id)) { 
                    throw new DataIntegrityViolationException("Shipping method name '" + dto.getName() + "' already exists.");
                }
            });
        }

        BeanUtils.copyProperties(dto, existingMethod, "id", "estimatedDelivery"); 
        ShippingMethod updatedMethod = shippingMethodRepository.save(existingMethod);
        logger.info("ADMIN: Shipping method updated successfully with ID: {}", updatedMethod.getId());
        return mapToShippingMethodDTO(updatedMethod);
    }

    @Override
    @Transactional
    public void deleteShippingMethod(Integer id) {
        logger.warn("ADMIN: Attempting to soft delete shipping method with ID: {}", id);
        ShippingMethod method = findShippingMethodByIdOrThrow(id);
        
        if (method.getIsActive()) { 
            method.setIsActive(false);
            shippingMethodRepository.save(method);
            logger.info("ADMIN: Shipping method ID {} marked as inactive.", id);
        } else {
            logger.info("ADMIN: Shipping method ID {} is already inactive.", id);
        }
        
        
    }

    
    private ShippingMethod findShippingMethodByIdOrThrow(Integer id) {
        return shippingMethodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShippingMethod", "id", id));
    }

    
    private ShippingMethodDTO mapToShippingMethodDTO(ShippingMethod method) {
        if (method == null) return null;
        ShippingMethodDTO dto = new ShippingMethodDTO();
        BeanUtils.copyProperties(method, dto);
        
        String estimated = "Không xác định";
        if (method.getEstimatedDaysMin() != null && method.getEstimatedDaysMax() != null) {
            if (method.getEstimatedDaysMin().equals(method.getEstimatedDaysMax())) {
                estimated = method.getEstimatedDaysMin() + " ngày";
            } else {
                estimated = method.getEstimatedDaysMin() + "-" + method.getEstimatedDaysMax() + " ngày";
            }
        } else if (method.getEstimatedDaysMin() != null) {
            estimated = "Từ " + method.getEstimatedDaysMin() + " ngày";
        } else if (method.getEstimatedDaysMax() != null) {
            estimated = "Tối đa " + method.getEstimatedDaysMax() + " ngày";
        }
        dto.setEstimatedDelivery(estimated);
        return dto;
    }
}