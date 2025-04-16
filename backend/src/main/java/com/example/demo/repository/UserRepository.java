// src/main/java/com/example/demo/repository/UserRepository.java
package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // <<< THÊM IMPORT NÀY
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer>, JpaSpecificationExecutor<User> { // <<< THÊM JpaSpecificationExecutor
    Optional<User> findByUsername(String username);

    Boolean existsByUsername(String username);

    // --- SỬA LẠI QUERY NÀY CHO ĐƠN GIẢN HƠN ---
    @Query("SELECT u FROM User u WHERE u.role = 'CUSTOMER' " +
            // Bây giờ chỉ cần kiểm tra :keyword null và so sánh LIKE với nó
            // :keyword bây giờ đã chứa '%' và là lowercase từ Service
            "AND (:keyword IS NULL OR lower(u.username) LIKE :keyword OR lower(u.fullName) LIKE :keyword) " +
            "AND (:tier IS NULL OR u.tier = :tier) " +
            "AND (:isActive IS NULL OR u.isActive = :isActive)")
    Page<User> findCustomers(
            @Param("keyword") String keyword, // Tham số này giờ là pattern đã xử lý
            @Param("tier") String tier,
            @Param("isActive") Boolean isActive,
            Pageable pageable
    ); // Giữ nguyên tên phương thức và các tham số khác

    /**
     * Lấy chi tiết khách hàng bằng ID, fetch kèm địa chỉ và đơn hàng (nếu cần).
     * Sử dụng @EntityGraph để tránh N+1 query.
     *
     * @param userId ID của khách hàng
     * @return Optional<User>
     */
    // @EntityGraph(attributePaths = {"addresses", "orders"}) // Uncomment và điều chỉnh nếu cần fetch eager
    Optional<User> findByIdAndRole(Integer userId, String role); // Thêm role để chắc chắn là CUSTOMER
}