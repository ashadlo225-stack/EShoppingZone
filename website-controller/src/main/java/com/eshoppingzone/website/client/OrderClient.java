package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "order-client", url = "${services.order-service.url:http://localhost:8084}")
public interface OrderClient {

    @PostMapping("/api/orders")
    ApiResponse<OrderDto> placeOrder(@RequestBody OrderRequestDto request);

    @GetMapping("/api/orders")
    ApiResponse<List<OrderDto>> getAllOrders(@RequestParam(value = "status", required = false) String status);

    @GetMapping("/api/orders/{id}")
    ApiResponse<OrderDto> getOrderById(@PathVariable("id") Long id);

    @GetMapping("/api/orders/customer/{customerId}")
    ApiResponse<List<OrderDto>> getOrdersByCustomer(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/orders/delivery-agent/{agentId}")
    ApiResponse<List<OrderDto>> getOrdersByDeliveryAgent(@PathVariable("agentId") Long agentId, @RequestParam(value = "status", required = false) String status);

    @PostMapping("/api/orders/{id}/assign-agent")
    ApiResponse<OrderDto> assignDeliveryAgent(@PathVariable("id") Long id, @RequestParam("agentId") Long agentId);

    @PostMapping("/api/orders/{id}/unassign-agent")
    ApiResponse<OrderDto> unassignDeliveryAgent(@PathVariable("id") Long id, @RequestParam(value = "reason", required = false) String reason);

    @PutMapping("/api/orders/{id}/status")
    ApiResponse<OrderDto> updateOrderStatus(@PathVariable("id") Long id, @RequestBody OrderStatusUpdateDto request);

    // Refund Management
    @PostMapping("/api/orders/refunds")
    ApiResponse<RefundResponse> requestRefund(@RequestBody CreateRefundRequest request);

    @GetMapping("/api/orders/refunds/customer/{customerId}")
    ApiResponse<List<RefundResponse>> getRefundsByCustomer(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/orders/refunds/order/{orderId}")
    ApiResponse<RefundResponse> getRefundByOrderId(@PathVariable("orderId") Long orderId);

    @GetMapping("/api/orders/refunds/admin")
    ApiResponse<List<RefundResponse>> getAllRefundRequests();

    @PutMapping("/api/orders/refunds/{refundId}/process")
    ApiResponse<RefundResponse> processRefund(@PathVariable("refundId") Long refundId, @RequestBody ProcessRefundRequest request);
}
