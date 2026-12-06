package com.eshoppingzone.order.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponValidationResponse {
    private boolean valid;
    private Long couponId;
    private String code;
    private String name;
    private BigDecimal discountPercentage;
    private BigDecimal discountAmount;
    private BigDecimal newTotal;
    private String message;
}
