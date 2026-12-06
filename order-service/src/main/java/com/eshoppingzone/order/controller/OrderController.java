package com.eshoppingzone.order.controller;

import com.eshoppingzone.order.dto.*;
import com.eshoppingzone.order.entity.OrderStatus;
import com.eshoppingzone.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Endpoints for placing orders, order history, status updates, and lifecycle management")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Place a new order (Checkout)")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse response = orderService.placeOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Order placed successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders(
            @RequestParam(required = false) OrderStatus status) {
        List<OrderResponse> orders = (status != null)
                ? orderService.getOrdersByStatus(status)
                : orderService.getAllOrders();
        return ResponseEntity.ok(ApiResponse.ok("Orders retrieved", orders));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        OrderResponse response = orderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.ok("Order retrieved", response));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all orders for a customer")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByCustomer(@PathVariable Long customerId) {
        List<OrderResponse> orders = orderService.getOrdersByCustomerId(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Customer orders retrieved", orders));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get all orders containing a specific product")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByProduct(@PathVariable Long productId) {
        List<OrderResponse> orders = orderService.getOrdersByProductId(productId);
        return ResponseEntity.ok(ApiResponse.ok("Product orders retrieved", orders));
    }

    @GetMapping("/delivery-agent/{agentId}")
    @Operation(summary = "Get all orders assigned to a delivery agent")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByDeliveryAgent(
            @PathVariable Long agentId,
            @RequestParam(required = false) OrderStatus status) {
        List<OrderResponse> orders = orderService.getOrdersByDeliveryAgent(agentId, status);
        return ResponseEntity.ok(ApiResponse.ok("Delivery agent orders retrieved", orders));
    }

    @PostMapping("/{id}/assign-agent")
    @Operation(summary = "Assign order to a delivery agent")
    public ResponseEntity<ApiResponse<OrderResponse>> assignAgent(
            @PathVariable Long id,
            @RequestParam Long agentId) {
        OrderResponse response = orderService.assignDeliveryAgent(id, agentId);
        return ResponseEntity.ok(ApiResponse.ok("Delivery agent assigned successfully", response));
    }

    @PostMapping("/{id}/unassign-agent")
    @Operation(summary = "Unassign delivery agent from an order (Rejection / Reassignment)")
    public ResponseEntity<ApiResponse<OrderResponse>> unassignAgent(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        OrderResponse response = orderService.unassignDeliveryAgent(id, reason);
        return ResponseEntity.ok(ApiResponse.ok("Delivery agent unassigned; order reset to READY_FOR_PICKUP", response));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update order status (Delivery Agent / Merchant / Admin)")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusUpdateRequest request) {
        OrderResponse response = orderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Order status updated", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an order")
    public ResponseEntity<ApiResponse<Void>> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.ok(ApiResponse.ok("Order deleted successfully", null));
    }

    // ==========================================
    // Refund Management Endpoints
    // ==========================================

    @PostMapping("/refunds")
    @Operation(summary = "Submit a refund request")
    public ResponseEntity<ApiResponse<RefundResponse>> requestRefund(@Valid @RequestBody CreateRefundRequest request) {
        RefundResponse response = orderService.requestRefund(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Refund request submitted successfully", response));
    }

    @GetMapping("/refunds/customer/{customerId}")
    @Operation(summary = "Get all refund requests for a customer")
    public ResponseEntity<ApiResponse<List<RefundResponse>>> getRefundsByCustomer(@PathVariable Long customerId) {
        List<RefundResponse> refunds = orderService.getRefundsByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Customer refund requests retrieved", refunds));
    }

    @GetMapping("/refunds/order/{orderId}")
    @Operation(summary = "Get refund request for an order")
    public ResponseEntity<ApiResponse<RefundResponse>> getRefundByOrderId(@PathVariable Long orderId) {
        RefundResponse refund = orderService.getRefundByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.ok("Order refund request retrieved", refund));
    }

    @GetMapping("/refunds/admin")
    @Operation(summary = "Get all refund requests for admin")
    public ResponseEntity<ApiResponse<List<RefundResponse>>> getAllRefundRequests() {
        List<RefundResponse> refunds = orderService.getAllRefundRequests();
        return ResponseEntity.ok(ApiResponse.ok("All refund requests retrieved", refunds));
    }

    @PutMapping("/refunds/{refundId}/process")
    @Operation(summary = "Approve or Reject a refund request (Admin)")
    public ResponseEntity<ApiResponse<RefundResponse>> processRefund(
            @PathVariable Long refundId,
            @Valid @RequestBody ProcessRefundRequest request) {
        RefundResponse response = orderService.processRefund(refundId, request);
        return ResponseEntity.ok(ApiResponse.ok("Refund request processed successfully", response));
    }
}
