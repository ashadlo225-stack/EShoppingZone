package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequestDto {
    private Long customerId;
    private Long addressId;
    private String customShippingAddress;
    private String paymentMode; // WALLET or CASH_ON_DELIVERY
    private Long directProductId;
    private Integer directQuantity;
    private String directVariant;
    private BigDecimal directPriceDelta;
    @Builder.Default
    private List<Long> selectedProductIds = new ArrayList<>();
    private String couponCode;
}
