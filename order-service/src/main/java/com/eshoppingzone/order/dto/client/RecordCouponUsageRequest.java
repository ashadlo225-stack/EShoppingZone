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
public class RecordCouponUsageRequest {
    private Long customerId;
    private Long orderId;
    private BigDecimal discountApplied;
}
