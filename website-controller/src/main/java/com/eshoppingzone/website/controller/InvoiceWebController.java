package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.OrderClient;
import com.eshoppingzone.website.client.ProfileClient;
import com.eshoppingzone.website.dto.*;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;

@Controller
@RequiredArgsConstructor
public class InvoiceWebController {

    private static final Logger log = LoggerFactory.getLogger(InvoiceWebController.class);

    private final OrderClient orderClient;
    private final ProfileClient profileClient;
    private final WebSessionService sessionService;

    @GetMapping("/orders/{orderId}/invoice")
    public String viewInvoice(@PathVariable Long orderId, Model model, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please sign in to access order invoices.");
            return "redirect:/login?redirect=/orders/" + orderId + "/invoice";
        }

        Long currentUserId = sessionService.getCurrentProfileId();
        UserSession currentUser = sessionService.getCurrentUser();

        try {
            ApiResponse<OrderDto> orderResp = orderClient.getOrderById(orderId);
            if (orderResp == null || !orderResp.isSuccess() || orderResp.getData() == null) {
                redirectAttributes.addFlashAttribute("errorMsg", "Order not found.");
                return "redirect:/orders";
            }

            OrderDto order = orderResp.getData();

            // Authorization: Customers can only view their own invoices, Admins can view any
            if (!currentUser.isAdmin() && !order.getCustomerId().equals(currentUserId)) {
                redirectAttributes.addFlashAttribute("errorMsg", "You are not authorized to view this invoice.");
                return "redirect:/orders";
            }

            // Customer profile info for invoice billing
            UserProfileDto customerProfile = null;
            try {
                ApiResponse<UserProfileDto> profResp = profileClient.getProfileById(order.getCustomerId());
                if (profResp != null && profResp.isSuccess() && profResp.getData() != null) {
                    customerProfile = profResp.getData();
                }
            } catch (Exception ignored) {}

            // Financial Calculations
            BigDecimal subtotal = order.getAmountPaid();
            BigDecimal gstRate = BigDecimal.valueOf(0.05); // 5% GST Included
            BigDecimal taxAmount = subtotal.multiply(gstRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal discount = BigDecimal.ZERO;

            model.addAttribute("order", order);
            model.addAttribute("customerProfile", customerProfile);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("subtotal", subtotal);
            model.addAttribute("taxAmount", taxAmount);
            model.addAttribute("discount", discount);
            model.addAttribute("invoiceNumber", "INV-" + (order.getOrderDate() != null ? order.getOrderDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")) : "2026") + "-" + order.getOrderId());

            return "invoice";

        } catch (Exception e) {
            log.error("Invoice generation error for Order ID {}: {}", orderId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Unable to load invoice: " + e.getMessage());
            return "redirect:/orders";
        }
    }
}
