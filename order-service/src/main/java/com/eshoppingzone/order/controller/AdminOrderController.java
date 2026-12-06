package com.eshoppingzone.order.controller;

import com.eshoppingzone.order.client.WalletServiceClient;
import com.eshoppingzone.order.dto.ApiResponse;
import com.eshoppingzone.order.dto.OrderResponse;
import com.eshoppingzone.order.dto.OrderStatusUpdateRequest;
import com.eshoppingzone.order.entity.Order;
import com.eshoppingzone.order.entity.OrderStatus;
import com.eshoppingzone.order.entity.PaymentStatus;
import com.eshoppingzone.order.exception.ResourceNotFoundException;
import com.eshoppingzone.order.mapper.OrderMapper;
import com.eshoppingzone.order.repository.OrderRepository;
import com.eshoppingzone.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Order APIs", description = "Administration of Orders, Delivery Assignment, Payments, and Controlled Refunds")
public class AdminOrderController {

    private static final Logger log = LoggerFactory.getLogger(AdminOrderController.class);

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrderService orderService;
    private final WalletServiceClient walletServiceClient;

    @GetMapping("/orders")
    @Operation(summary = "Get all orders with optional status filter")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders(@RequestParam(value = "status", required = false) String status) {
        List<Order> orders = orderRepository.findAll();
        if (status != null && !status.isBlank()) {
            orders = orders.stream()
                    .filter(o -> o.getOrderStatus() != null && o.getOrderStatus().name().equalsIgnoreCase(status))
                    .collect(Collectors.toList());
        }
        List<OrderResponse> responses = orders.stream()
                .map(orderMapper::toOrderResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("Orders retrieved", responses));
    }

    @GetMapping("/orders/{id}")
    @Operation(summary = "Get order details by order ID")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
        return ResponseEntity.ok(ApiResponse.ok("Order retrieved", orderMapper.toOrderResponse(order)));
    }

    @GetMapping("/orders/status/{status}")
    @Operation(summary = "Get orders by status")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByStatus(@PathVariable String status) {
        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> o.getOrderStatus() != null && o.getOrderStatus().name().equalsIgnoreCase(status))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("Orders retrieved", orders.stream().map(orderMapper::toOrderResponse).collect(Collectors.toList())));
    }

    @GetMapping("/orders/customer/{customerId}")
    @Operation(summary = "Get orders by customer ID")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByCustomer(@PathVariable Long customerId) {
        List<Order> orders = orderRepository.findByCustomerId(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Customer orders retrieved", orders.stream().map(orderMapper::toOrderResponse).collect(Collectors.toList())));
    }

    @PutMapping("/orders/{id}/status")
    @Operation(summary = "Update order status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody OrderStatusUpdateRequest request) {
        OrderResponse response = orderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Order status updated successfully", response));
    }

    @PutMapping("/orders/{orderId}/assign-delivery/{deliveryAgentId}")
    @Operation(summary = "Assign order to a delivery agent")
    public ResponseEntity<ApiResponse<OrderResponse>> assignDeliveryAgent(
            @PathVariable Long orderId,
            @PathVariable Long deliveryAgentId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        order.setDeliveryAgentId(deliveryAgentId);
        if (order.getOrderStatus() == OrderStatus.CONFIRMED || order.getOrderStatus() == OrderStatus.CREATED) {
            order.setOrderStatus(OrderStatus.PROCESSING);
        }
        Order saved = orderRepository.save(order);
        log.info("Order #{} assigned to Delivery Agent #{}", orderId, deliveryAgentId);
        return ResponseEntity.ok(ApiResponse.ok("Order assigned to delivery agent successfully", orderMapper.toOrderResponse(saved)));
    }

    @PostMapping("/orders/{orderId}/refund")
    @Operation(summary = "Process controlled refund for order")
    public ResponseEntity<ApiResponse<OrderResponse>> refundOrder(
            @PathVariable Long orderId,
            @RequestParam(value = "remarks", required = false) String remarks) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        if (order.getPaymentStatus() == PaymentStatus.REFUNDED) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Order payment has already been refunded"));
        }

        try {
            walletServiceClient.refund(order.getCustomerId(), orderId, order.getAmountPaid(), remarks != null ? remarks : "Order Cancellation Refund");
            order.setPaymentStatus(PaymentStatus.REFUNDED);
            order.setOrderStatus(OrderStatus.CANCELLED);
            Order saved = orderRepository.save(order);
            return ResponseEntity.ok(ApiResponse.ok("Refund processed and credited to customer wallet", orderMapper.toOrderResponse(saved)));
        } catch (Exception e) {
            log.error("Failed to execute wallet refund for order #{}: {}", orderId, e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to process refund: " + e.getMessage()));
        }
    }

    @GetMapping("/payments")
    @Operation(summary = "Get payment records across all orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getPayments(
            @RequestParam(value = "mode", required = false) String mode,
            @RequestParam(value = "status", required = false) String status) {
        List<Order> orders = orderRepository.findAll();
        if (mode != null && !mode.isBlank()) {
            orders = orders.stream()
                    .filter(o -> o.getPaymentMode() != null && o.getPaymentMode().name().equalsIgnoreCase(mode))
                    .collect(Collectors.toList());
        }
        if (status != null && !status.isBlank()) {
            orders = orders.stream()
                    .filter(o -> o.getPaymentStatus() != null && o.getPaymentStatus().name().equalsIgnoreCase(status))
                    .collect(Collectors.toList());
        }
        List<OrderResponse> responses = orders.stream()
                .map(orderMapper::toOrderResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("Payments retrieved", responses));
    }
} 
