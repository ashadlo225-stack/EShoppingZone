package com.eshoppingzone.website.service;

import com.eshoppingzone.website.client.CouponClient;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.CouponDto;
import com.eshoppingzone.website.dto.CouponValidationRequestDto;
import com.eshoppingzone.website.dto.CouponValidationResponseDto;
import lombok.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private static final Logger log = LoggerFactory.getLogger(CouponService.class);

    private final CouponClient couponClient;

    @Data
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CouponResult {
        private boolean valid;
        private String code;
        private String description;
        private BigDecimal discountAmount;
        private BigDecimal newTotal;
        private String message;
    }

    public List<CouponDto> getAvailableCoupons() {
        try {
            ApiResponse<List<CouponDto>> response = couponClient.getAvailableCoupons();
            if (response != null && response.isSuccess() && response.getData() != null) {
                return response.getData();
            }
        } catch (Exception e) {
            log.warn("Failed to fetch available coupons from order-service: {}", e.getMessage());
        }
        return Collections.emptyList();
    }

    public CouponResult applyCoupon(String code, BigDecimal subtotal) {
        return applyCoupon(code, subtotal, 0L);
    }

    public CouponResult applyCoupon(String code, BigDecimal subtotal, Long customerId) {
        if (code == null || code.trim().isBlank()) {
            return CouponResult.builder()
                    .valid(false)
                    .message("Please enter a valid coupon code.")
                    .discountAmount(BigDecimal.ZERO)
                    .newTotal(subtotal != null ? subtotal : BigDecimal.ZERO)
                    .build();
        }

        String cleanCode = code.trim().toUpperCase();

        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return CouponResult.builder()
                    .valid(false)
                    .message("Order subtotal is invalid.")
                    .discountAmount(BigDecimal.ZERO)
                    .newTotal(BigDecimal.ZERO)
                    .build();
        }

        try {
            CouponValidationRequestDto req = CouponValidationRequestDto.builder()
                    .couponCode(cleanCode)
                    .customerId(customerId != null ? customerId : 0L)
                    .subtotal(subtotal)
                    .build();

            ApiResponse<CouponValidationResponseDto> resp = couponClient.validateCoupon(req);
            if (resp != null && resp.getData() != null) {
                CouponValidationResponseDto data = resp.getData();
                return CouponResult.builder()
                        .valid(data.isValid())
                        .code(data.getCode())
                        .description(data.getName())
                        .discountAmount(data.getDiscountAmount())
                        .newTotal(data.getNewTotal())
                        .message(data.getMessage())
                        .build();
            } else {
                return CouponResult.builder()
                        .valid(false)
                        .code(cleanCode)
                        .message(resp != null ? resp.getMessage() : "Invalid coupon code.")
                        .discountAmount(BigDecimal.ZERO)
                        .newTotal(subtotal)
                        .build();
            }
        } catch (Exception e) {
            log.error("Error validating coupon via backend: {}", e.getMessage());
            return CouponResult.builder()
                    .valid(false)
                    .code(cleanCode)
                    .message("Could not validate coupon. Please try again.")
                    .discountAmount(BigDecimal.ZERO)
                    .newTotal(subtotal)
                    .build();
        }
    }
}
