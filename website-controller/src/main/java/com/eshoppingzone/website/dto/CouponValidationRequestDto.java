package com.eshoppingzone.website.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponValidationRequestDto {

    @NotBlank(message = "Coupon code is required")
    private String couponCode;

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Subtotal amount is required")
    private BigDecimal subtotal;
}
