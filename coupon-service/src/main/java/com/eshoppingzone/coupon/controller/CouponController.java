package com.eshoppingzone.coupon.controller;

import com.eshoppingzone.coupon.dto.*;
import com.eshoppingzone.coupon.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
@Tag(name = "Coupons", description = "Endpoints for creating, managing, listing, and validating discount coupons")
public class CouponController {

    private final CouponService couponService;

    @PostMapping
    @Operation(summary = "Create a new coupon (Admin)")
    public ResponseEntity<ApiResponse<CouponResponse>> createCoupon(@Valid @RequestBody CouponRequest request) {
        CouponResponse response = couponService.createCoupon(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Coupon created successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing coupon (Admin)")
    public ResponseEntity<ApiResponse<CouponResponse>> updateCoupon(
            @PathVariable Long id,
            @Valid @RequestBody CouponRequest request) {
        CouponResponse response = couponService.updateCoupon(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Coupon updated successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all coupons (Admin)")
    public ResponseEntity<ApiResponse<List<CouponResponse>>> getAllCoupons() {
        List<CouponResponse> coupons = couponService.getAllCoupons();
        return ResponseEntity.ok(ApiResponse.ok("Coupons retrieved successfully", coupons));
    }

    @GetMapping("/available")
    @Operation(summary = "Get all currently active and valid coupons (Customers)")
    public ResponseEntity<ApiResponse<List<CouponResponse>>> getAvailableCoupons() {
        List<CouponResponse> coupons = couponService.getAvailableCoupons();
        return ResponseEntity.ok(ApiResponse.ok("Available coupons retrieved", coupons));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get coupon by ID")
    public ResponseEntity<ApiResponse<CouponResponse>> getCouponById(@PathVariable Long id) {
        CouponResponse response = couponService.getCouponById(id);
        return ResponseEntity.ok(ApiResponse.ok("Coupon retrieved", response));
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get coupon by code")
    public ResponseEntity<ApiResponse<CouponResponse>> getCouponByCode(@PathVariable String code) {
        CouponResponse response = couponService.getCouponByCode(code);
        return ResponseEntity.ok(ApiResponse.ok("Coupon retrieved", response));
    }

    @RequestMapping(value = "/{id}/toggle", method = {RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT})
    @Operation(summary = "Toggle active status of a coupon (Admin)")
    public ResponseEntity<ApiResponse<CouponResponse>> toggleCouponStatus(@PathVariable Long id) {
        CouponResponse response = couponService.toggleCouponStatus(id);
        return ResponseEntity.ok(ApiResponse.ok("Coupon status updated", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a coupon (Admin)")
    public ResponseEntity<ApiResponse<Void>> deleteCoupon(@PathVariable Long id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.ok(ApiResponse.ok("Coupon deleted successfully", null));
    }

    @PostMapping("/validate")
    @Operation(summary = "Validate a coupon code and calculate discount (Checkout)")
    public ResponseEntity<ApiResponse<CouponValidationResponse>> validateCoupon(
            @Valid @RequestBody CouponValidationRequest request) {
        CouponValidationResponse response = couponService.validateCoupon(request);
        return ResponseEntity.ok(ApiResponse.ok(response.getMessage(), response));
    }

    @PostMapping("/{id}/usage")
    @Operation(summary = "Record that a coupon was redeemed by an order (called by order-service)")
    public ResponseEntity<ApiResponse<Void>> recordUsage(
            @PathVariable Long id,
            @Valid @RequestBody com.eshoppingzone.coupon.dto.RecordUsageRequest request) {
        couponService.recordCouponUsage(id, request.getCustomerId(), request.getOrderId(), request.getDiscountApplied());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Coupon usage recorded", null));
    }
}
