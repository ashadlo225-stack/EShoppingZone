package com.eshoppingzone.order.dto;

import com.eshoppingzone.order.entity.OrderStatus;
import com.eshoppingzone.order.entity.PaymentMode;
import com.eshoppingzone.order.entity.PaymentStatus;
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
public class OrderResponse {
    private Long orderId;
    private LocalDateTime orderDate;
    private Long customerId;
    private BigDecimal amountPaid;
    private OrderStatus orderStatus;
    private PaymentMode paymentMode;
    private PaymentStatus paymentStatus;
    private Integer totalQuantity;
    private Long deliveryAgentId;
    private String deliveryOtp;
    private String deliveryProof;
    private String shippingAddress;
    private String couponCode;
    private BigDecimal discountAmount;
    private List<OrderItemResponse> orderItems;
}
