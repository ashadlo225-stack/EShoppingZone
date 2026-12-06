package com.eshoppingzone.coupon.service;

import com.eshoppingzone.coupon.dto.CouponRequest;
import com.eshoppingzone.coupon.dto.CouponResponse;
import com.eshoppingzone.coupon.dto.CouponValidationRequest;
import com.eshoppingzone.coupon.dto.CouponValidationResponse;
import com.eshoppingzone.coupon.entity.CouponUsage;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {

    CouponResponse createCoupon(CouponRequest request);

    CouponResponse updateCoupon(Long id, CouponRequest request);

    CouponResponse getCouponById(Long id);

    CouponResponse getCouponByCode(String code);

    List<CouponResponse> getAllCoupons();

    List<CouponResponse> getAvailableCoupons();

    CouponResponse toggleCouponStatus(Long id);

    void deleteCoupon(Long id);

    CouponValidationResponse validateCoupon(CouponValidationRequest request);

    CouponUsage recordCouponUsage(Long couponId, Long customerId, Long orderId, BigDecimal discountApplied);
}
