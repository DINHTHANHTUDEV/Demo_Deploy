package com.example.demo.repository;

import com.example.demo.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    
    List<Address> findByUserId(Integer userId);

    
    Optional<Address> findByUserIdAndIsDefaultShippingTrue(Integer userId);
    Optional<Address> findByUserIdAndIsDefaultBillingTrue(Integer userId);
}