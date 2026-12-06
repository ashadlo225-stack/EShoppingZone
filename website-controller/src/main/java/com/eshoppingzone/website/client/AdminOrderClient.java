package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.OrderDto;
import com.eshoppingzone.website.dto.OrderStatusUpdateDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "admin-order-client", url = "${services.order-service.url:http://localhost:8084}")
public interface AdminOrderClient {

    @GetMapping("/api/admin/orders")
    ApiResponse<List<OrderDto>> getAllOrders(@RequestParam(value = "status", required = false) String status);

    @GetMapping("/api/admin/orders/{id}")
    ApiResponse<OrderDto> getOrderById(@PathVariable("id") Long id);

    @GetMapping("/api/admin/orders/status/{status}")
    ApiResponse<List<OrderDto>> getOrdersByStatus(@PathVariable("status") String status);

    @GetMapping("/api/admin/orders/customer/{customerId}")
    ApiResponse<List<OrderDto>> getOrdersByCustomer(@PathVariable("customerId") Long customerId);

    @PutMapping("/api/admin/orders/{id}/status")
    ApiResponse<OrderDto> updateOrderStatus(@PathVariable("id") Long id, @RequestBody OrderStatusUpdateDto request);

    @PutMapping("/api/admin/orders/{orderId}/assign-delivery/{deliveryAgentId}")
    ApiResponse<OrderDto> assignDeliveryAgent(
            @PathVariable("orderId") Long orderId,
            @PathVariable("deliveryAgentId") Long deliveryAgentId);

    @PostMapping("/api/admin/orders/{orderId}/refund")
    ApiResponse<OrderDto> refundOrder(
            @PathVariable("orderId") Long orderId,
            @RequestParam(value = "remarks", required = false) String remarks);

    @GetMapping("/api/admin/payments")
    ApiResponse<List<OrderDto>> getPayments(
            @RequestParam(value = "mode", required = false) String mode,
            @RequestParam(value = "status", required = false) String status);
}
