package com.eshoppingzone.order.dto;

import com.eshoppingzone.order.entity.PaymentMode;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    private Long addressId;

    private String customShippingAddress;

    @NotNull(message = "Payment mode is required (WALLET or CASH_ON_DELIVERY)")
    private PaymentMode paymentMode;

    private Long directProductId;

    private Integer directQuantity;

    private String directVariant;

    private java.math.BigDecimal directPriceDelta;

    private java.util.List<Long> selectedProductIds;

    private String couponCode;
}
