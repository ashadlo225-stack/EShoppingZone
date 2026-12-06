package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    private Long orderId;
    private LocalDateTime orderDate;
    private Long customerId;
    private BigDecimal amountPaid;
    private String orderStatus;
    private String paymentMode;
    private String paymentStatus;
    private Integer totalQuantity;
    private Long deliveryAgentId;
    private String deliveryOtp;
    private String deliveryProof;
    private String shippingAddress;
    private String couponCode;
    private BigDecimal discountAmount;
    private List<OrderItemDto> orderItems;
}
