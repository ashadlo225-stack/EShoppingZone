package com.eshoppingzone.order.mapper;

import com.eshoppingzone.order.dto.OrderItemResponse;
import com.eshoppingzone.order.dto.OrderResponse;
import com.eshoppingzone.order.entity.Order;
import com.eshoppingzone.order.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderItemResponse toItemResponse(OrderItem item) {
        if (item == null) return null;
        return OrderItemResponse.builder()
                .orderItemId(item.getOrderItemId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .productImage(item.getProductImage())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }

    public OrderResponse toOrderResponse(Order order) {
        if (order == null) return null;
        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .orderDate(order.getOrderDate())
                .customerId(order.getCustomerId())
                .amountPaid(order.getAmountPaid())
                .orderStatus(order.getOrderStatus())
                .paymentMode(order.getPaymentMode())
                .paymentStatus(order.getPaymentStatus())
                .totalQuantity(order.getTotalQuantity())
                .deliveryAgentId(order.getDeliveryAgentId())
                .deliveryOtp(order.getDeliveryOtp())
                .deliveryProof(order.getDeliveryProof())
                .shippingAddress(order.getShippingAddress())
                .couponCode(order.getCouponCode())
                .discountAmount(order.getDiscountAmount())
                .orderItems(order.getOrderItems() != null
                        ? order.getOrderItems().stream().map(this::toItemResponse).collect(Collectors.toList())
                        : null)
                .build();
    }
}
