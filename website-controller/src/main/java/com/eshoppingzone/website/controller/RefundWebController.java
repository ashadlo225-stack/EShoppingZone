package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.OrderClient;
import com.eshoppingzone.website.dto.*;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class RefundWebController {

    private static final Logger log = LoggerFactory.getLogger(RefundWebController.class);

    private final OrderClient orderClient;
    private final WebSessionService sessionService;

    @PostMapping("/orders/{orderId}/refund")
    public String submitRefundRequest(
            @PathVariable Long orderId,
            @RequestParam String reason,
            @RequestParam(required = false) String comments,
            @RequestParam(required = false) BigDecimal amount,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please sign in to submit a refund request.");
            return "redirect:/login";
        }

        Long customerId = sessionService.getCurrentProfileId();

        try {
            CreateRefundRequest request = CreateRefundRequest.builder()
                    .orderId(orderId)
                    .customerId(customerId)
                    .amount(amount)
                    .reason(reason)
                    .comments(comments)
                    .build();

            ApiResponse<RefundResponse> resp = orderClient.requestRefund(request);
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Refund request for Order #" + orderId + " submitted successfully! Our support team will review it within 24 hours.");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to submit refund request.");
            }
        } catch (Exception e) {
            log.error("Refund submission error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Unable to submit refund request: " + e.getMessage());
        }

        return "redirect:/orders/" + orderId;
    }

    // Admin Refund Management Portal
    @GetMapping("/admin/refunds")
    public String adminRefunds(Model model, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn() || !sessionService.getCurrentUser().isAdmin()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Administrator privileges required to access refund management.");
            return "redirect:/login";
        }

        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        try {
            ApiResponse<List<RefundResponse>> resp = orderClient.getAllRefundRequests();
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                model.addAttribute("refunds", resp.getData());
            } else {
                model.addAttribute("refunds", new ArrayList<>());
            }
        } catch (Exception e) {
            log.error("Error loading admin refunds: {}", e.getMessage());
            model.addAttribute("refunds", new ArrayList<>());
        }

        return "admin/refunds";
    }

    @PostMapping("/admin/refunds/{refundId}/process")
    public String processAdminRefund(
            @PathVariable Long refundId,
            @RequestParam String action,
            @RequestParam(required = false) String adminNotes,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn() || !sessionService.getCurrentUser().isAdmin()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Administrator privileges required.");
            return "redirect:/login";
        }

        try {
            ProcessRefundRequest request = ProcessRefundRequest.builder()
                    .action(action)
                    .adminNotes(adminNotes)
                    .build();

            ApiResponse<RefundResponse> resp = orderClient.processRefund(refundId, request);
            if (resp != null && resp.isSuccess()) {
                String actionText = "APPROVED".equalsIgnoreCase(action) ? "approved and credited to customer's wallet" : "rejected";
                redirectAttributes.addFlashAttribute("successMsg", "Refund request #" + refundId + " has been " + actionText + ".");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to process refund.");
            }
        } catch (Exception e) {
            log.error("Admin refund processing error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Error processing refund: " + e.getMessage());
        }

        return "redirect:/admin/refunds";
    }
}
