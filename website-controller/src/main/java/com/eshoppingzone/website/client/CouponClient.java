package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "coupon-client", url = "${services.coupon-service.url:http://localhost:8088}")
public interface CouponClient {

    @PostMapping("/api/coupons")
    ApiResponse<CouponDto> createCoupon(@RequestBody CouponRequestDto request);

    @PutMapping("/api/coupons/{id}")
    ApiResponse<CouponDto> updateCoupon(@PathVariable("id") Long id, @RequestBody CouponRequestDto request);

    @GetMapping("/api/coupons")
    ApiResponse<List<CouponDto>> getAllCoupons();

    @GetMapping("/api/coupons/available")
    ApiResponse<List<CouponDto>> getAvailableCoupons();

    @GetMapping("/api/coupons/{id}")
    ApiResponse<CouponDto> getCouponById(@PathVariable("id") Long id);

    @GetMapping("/api/coupons/code/{code}")
    ApiResponse<CouponDto> getCouponByCode(@PathVariable("code") String code);

    @PostMapping("/api/coupons/{id}/toggle")
    ApiResponse<CouponDto> toggleCouponStatus(@PathVariable("id") Long id);

    @DeleteMapping("/api/coupons/{id}")
    ApiResponse<Void> deleteCoupon(@PathVariable("id") Long id);

    @PostMapping("/api/coupons/validate")
    ApiResponse<CouponValidationResponseDto> validateCoupon(@RequestBody CouponValidationRequestDto request);
}
