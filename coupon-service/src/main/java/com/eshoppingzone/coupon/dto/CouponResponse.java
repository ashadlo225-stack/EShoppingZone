package com.eshoppingzone.coupon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponResponse {

    private Long couponId;
    private String code;
    private String name;
    private BigDecimal discountPercentage;
    private BigDecimal minOrderAmount;
    private BigDecimal maxDiscountAmount;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer usageLimit;
    private Integer usedCount;
    private Integer perCustomerLimit;
    private Boolean active;
    private Boolean isExpired;
    private Boolean isValidNow;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
