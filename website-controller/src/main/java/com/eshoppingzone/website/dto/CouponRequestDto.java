package com.eshoppingzone.website.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponRequestDto {

    @NotBlank(message = "Coupon Code is required")
    @Size(min = 3, max = 50, message = "Coupon Code must be between 3 and 50 characters")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Coupon Code can only contain letters, numbers, hyphens, and underscores")
    private String code;

    @NotBlank(message = "Coupon Name is required")
    @Size(min = 3, max = 100, message = "Coupon Name must be between 3 and 100 characters")
    private String name;

    @NotNull(message = "Discount Percentage is required")
    @DecimalMin(value = "0.01", message = "Discount Percentage must be greater than 0")
    @DecimalMax(value = "100.00", message = "Discount Percentage cannot exceed 100%")
    private BigDecimal discountPercentage;

    @NotNull(message = "Minimum Order Amount is required")
    @DecimalMin(value = "0.00", message = "Minimum Order Amount cannot be negative")
    private BigDecimal minOrderAmount;

    @NotNull(message = "Maximum Discount Amount is required")
    @DecimalMin(value = "0.01", message = "Maximum Discount Amount must be greater than 0")
    private BigDecimal maxDiscountAmount;

    @NotNull(message = "Start Date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime startDate;

    @NotNull(message = "End Date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime endDate;

    @NotNull(message = "Usage Limit is required")
    @Min(value = 1, message = "Usage Limit must be at least 1")
    private Integer usageLimit;

    @NotNull(message = "Per-Customer Usage Limit is required")
    @Min(value = 1, message = "Per-Customer Usage Limit must be at least 1")
    private Integer perCustomerLimit;

    @Builder.Default
    private Boolean active = true;
}
