
package com.example.demo.dto.promotion;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat; 
import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data 
public class CreateUpdatePromotionDTO {

    @NotBlank(message = "Mã khuyến mãi không được để trống")
    @Size(max = 50, message = "Mã không được vượt quá 50 ký tự")
    @Pattern(regexp = "^[A-Z0-9]+$", message = "Mã chỉ được chứa chữ cái VIẾT HOA và số") 
    private String code;

    @Size(max = 255, message = "Tên không được vượt quá 255 ký tự")
    private String name; 

    @Size(max = 500, message = "Mô tả không được vượt quá 500 ký tự")
    private String description; 

    @NotBlank(message = "Loại giảm giá không được để trống")
    @Pattern(regexp = "PERCENTAGE|FIXED_AMOUNT", message = "Loại giảm giá không hợp lệ. Sử dụng PERCENTAGE hoặc FIXED_AMOUNT")
    private String discountType;

    @NotNull(message = "Giá trị giảm giá không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá trị giảm giá phải là số dương") 
    private BigDecimal discountValue;

    @NotNull(message = "Ngày bắt đầu không được để trống")
    @FutureOrPresent(message = "Ngày bắt đầu phải là ngày hiện tại hoặc tương lai")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) 
    private LocalDateTime startDate;

    @NotNull(message = "Ngày kết thúc không được để trống")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) 
    private LocalDateTime endDate;

    
    

    @Min(value = 1, message = "Số lượt sử dụng tối đa phải ít nhất là 1")
    private Integer maxUsage; 

    @DecimalMin(value = "0.0", message = "Giá trị đơn hàng tối thiểu không được âm")
    private BigDecimal minOrderValue; 

    
    @NotNull(message = "Trạng thái hoạt động không được để trống")
    private Boolean isActive = true;

    
    
    @Pattern(regexp = "^([A-Z]+(,[A-Z]+)*)?$", message = "Định dạng bậc không hợp lệ (VD: SILVER,GOLD hoặc để trống)")
    private String targetTiers; 

    
    @AssertTrue(message = "Ngày kết thúc phải sau hoặc bằng ngày bắt đầu")
    public boolean isEndDateAfterStartDate() {
        
        if (startDate == null || endDate == null) {
            return true;
        }
        
        
        return !endDate.isBefore(startDate);
    }

    
    @AssertTrue(message = "Giá trị giảm giá phần trăm phải lớn hơn 0 và nhỏ hơn hoặc bằng 100")
    public boolean isValidPercentage() {
        
        if ("PERCENTAGE".equals(discountType)) {
            
            return discountValue != null &&
                    discountValue.compareTo(BigDecimal.ZERO) > 0 &&
                    discountValue.compareTo(new BigDecimal("100")) <= 0;
        }
        
        return true;
    }

    
    
}