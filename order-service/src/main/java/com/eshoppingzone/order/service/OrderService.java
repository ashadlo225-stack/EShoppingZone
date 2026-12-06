package com.eshoppingzone.order.service;

import com.eshoppingzone.order.dto.*;
import com.eshoppingzone.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderService {
    OrderResponse placeOrder(OrderRequest request);
    List<OrderResponse> getAllOrders();
    OrderResponse getOrderById(Long orderId);
    List<OrderResponse> getOrdersByCustomerId(Long customerId);
    List<OrderResponse> getOrdersByStatus(OrderStatus status);
    List<OrderResponse> getOrdersByProductId(Long productId);
    OrderResponse updateOrderStatus(Long orderId, OrderStatusUpdateRequest request);
    void deleteOrder(Long orderId);

    List<OrderResponse> getOrdersByDeliveryAgent(Long deliveryAgentId, OrderStatus status);
    OrderResponse assignDeliveryAgent(Long orderId, Long deliveryAgentId);
    OrderResponse unassignDeliveryAgent(Long orderId, String reason);
    OrderResponse updatePickupStatus(Long orderId, OrderStatus targetStatus, String remarks, Long agentId);

    // Refund Management
    RefundResponse requestRefund(CreateRefundRequest request);
    List<RefundResponse> getRefundsByCustomer(Long customerId);
    RefundResponse getRefundByOrderId(Long orderId);
    List<RefundResponse> getAllRefundRequests();
    Page<RefundResponse> getAllRefundRequestsPaged(Pageable pageable);
    RefundResponse processRefund(Long refundId, ProcessRefundRequest request);
}
