package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.OrderClient;
import com.eshoppingzone.website.dto.CreateRefundRequest;
import com.eshoppingzone.website.dto.RefundResponse;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.OrderDto;
import com.eshoppingzone.website.dto.OrderStatusUpdateDto;
import com.eshoppingzone.website.dto.UserSession;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderWebController {

    private static final Logger log = LoggerFactory.getLogger(OrderWebController.class);

    private final OrderClient orderClient;
    private final WebSessionService sessionService;

    @GetMapping
    public String viewOrderHistory(Model model) {
        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        model.addAttribute("currentUser", user);
        model.addAttribute("isLoggedIn", true);

        try {
            ApiResponse<List<OrderDto>> response = orderClient.getOrdersByCustomer(user.getProfileId());
            if (response != null && response.isSuccess() && response.getData() != null) {
                model.addAttribute("orders", response.getData());
            } else {
                model.addAttribute("orders", new ArrayList<>());
            }
        } catch (Exception e) {
            log.error("Failed to fetch order history for customer {}: {}", user.getProfileId(), e.getMessage());
            model.addAttribute("orders", new ArrayList<>());
            model.addAttribute("errorMsg", "Unable to load orders at this moment.");
        }

        return "orders";
    }

    @GetMapping("/{id}")
    public String viewOrderDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        model.addAttribute("currentUser", user);
        model.addAttribute("isLoggedIn", true);

        try {
            ApiResponse<OrderDto> response = orderClient.getOrderById(id);
            if (response != null && response.isSuccess() && response.getData() != null) {
                OrderDto order = response.getData();
                // Security check: only allow own orders or merchant/delivery agent
                if (!user.isMerchant() && !user.isDeliveryAgent() && !order.getCustomerId().equals(user.getProfileId())) {
                    redirectAttributes.addFlashAttribute("errorMsg", "You are not authorized to view this order.");
                    return "redirect:/orders";
                }
                model.addAttribute("order", order);

                // Check for refund/return record
                try {
                    ApiResponse<RefundResponse> refundResp = orderClient.getRefundByOrderId(id);
                    if (refundResp != null && refundResp.isSuccess() && refundResp.getData() != null) {
                        model.addAttribute("refund", refundResp.getData());
                    }
                } catch (Exception re) {
                    log.debug("No refund record for order #{}: {}", id, re.getMessage());
                }

                return "order-details";
            }
        } catch (Exception e) {
            log.error("Failed to load order details for ID {}: {}", id, e.getMessage());
        }
        return "redirect:/orders";
    }

    @PostMapping("/{id}/return")
    public String requestOrderReturn(
            @PathVariable Long id,
            @RequestParam String reason,
            @RequestParam(required = false) String comments,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        try {
            ApiResponse<OrderDto> orderResp = orderClient.getOrderById(id);
            if (orderResp == null || !orderResp.isSuccess() || orderResp.getData() == null) {
                redirectAttributes.addFlashAttribute("errorMsg", "Order not found");
                return "redirect:/orders";
            }
            OrderDto order = orderResp.getData();

            CreateRefundRequest refundReq = CreateRefundRequest.builder()
                    .orderId(id)
                    .customerId(user.getProfileId())
                    .amount(order.getAmountPaid())
                    .reason(reason)
                    .comments(comments != null ? comments : "Return requested by customer")
                    .build();

            ApiResponse<RefundResponse> response = orderClient.requestRefund(refundReq);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Return request submitted successfully! The merchant has been notified to review and refund.");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Failed to submit return request: " + (response != null ? response.getMessage() : ""));
            }
        } catch (Exception e) {
            log.error("Failed to submit return request for order #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to submit return request: " + e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        try {
            OrderStatusUpdateDto request = OrderStatusUpdateDto.builder()
                    .orderStatus("CANCELLED")
                    .remarks("Cancelled by customer")
                    .build();

            ApiResponse<OrderDto> response = orderClient.updateOrderStatus(id, request);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Order #" + id + " has been cancelled. Any wallet payments have been refunded.");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Cancellation failed: " + (response != null ? response.getMessage() : ""));
            }
        } catch (Exception e) {
            log.error("Order cancellation failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to cancel order: " + e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/status")
    public String updateOrderStatusByStaff(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String returnUrl,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        if (!user.isDeliveryAgent() && !user.isMerchant()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Access Denied: Only Delivery Agents and Merchants can update status.");
            return (returnUrl != null && !returnUrl.isBlank()) ? "redirect:" + returnUrl : "redirect:/orders/" + id;
        }

        try {
            OrderStatusUpdateDto request = OrderStatusUpdateDto.builder()
                    .orderStatus(status)
                    .remarks("Status updated to " + status + " by " + user.getFullName())
                    .build();

            ApiResponse<OrderDto> response = orderClient.updateOrderStatus(id, request);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Order #" + id + " status updated to " + status + "!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Failed to update status: " + (response != null ? response.getMessage() : ""));
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to update order status: " + e.getMessage());
        }

        if (returnUrl != null && !returnUrl.isBlank()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/orders/" + id;
    }

    @GetMapping("/{id}/live-status")
    @ResponseBody
    public ApiResponse<OrderDto> getLiveOrderStatus(@PathVariable Long id) {
        try {
            return orderClient.getOrderById(id);
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve live status: " + e.getMessage());
        }
    }
}
