package com.eshoppingzone.order.client;

import com.eshoppingzone.order.dto.ApiResponse;
import com.eshoppingzone.order.dto.client.CouponValidationRequest;
import com.eshoppingzone.order.dto.client.CouponValidationResponse;
import com.eshoppingzone.order.dto.client.RecordCouponUsageRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "coupon-service", url = "${services.coupon-service.url:http://localhost:8088}")
public interface CouponServiceClient {

    @PostMapping("/api/coupons/validate")
    ApiResponse<CouponValidationResponse> validateCoupon(@RequestBody CouponValidationRequest request);

    @PostMapping("/api/coupons/{couponId}/usage")
    ApiResponse<Void> recordUsage(@PathVariable("couponId") Long couponId,
                                  @RequestBody RecordCouponUsageRequest request);
}
