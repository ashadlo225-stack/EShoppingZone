package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.SupportClient;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.SupportTicketDto;
import com.eshoppingzone.website.dto.UserSession;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequiredArgsConstructor
public class SupportWebController {

    private static final Logger log = LoggerFactory.getLogger(SupportWebController.class);

    private final WebSessionService sessionService;
    private final SupportClient supportClient;

    private List<SupportTicketDto> unwrap(ApiResponse<List<SupportTicketDto>> response) {
        if (response != null && response.isSuccess() && response.getData() != null) {
            return response.getData();
        }
        return Collections.emptyList();
    }

    // Customer Portal: View and Submit Support Tickets
    @GetMapping("/support")
    public String customerSupportPortal(
            @RequestParam(required = false) Long orderId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please log in to contact support or track your tickets.");
            return "redirect:/login?redirect=/support";
        }

        UserSession user = sessionService.getCurrentUser();
        model.addAttribute("currentUser", user);
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("presetOrderId", orderId);

        List<SupportTicketDto> userTickets = Collections.emptyList();
        try {
            userTickets = unwrap(supportClient.getTicketsByCustomer(user.getProfileId()));
        } catch (Exception e) {
            log.warn("Could not load support tickets for customer {}: {}", user.getProfileId(), e.getMessage());
            model.addAttribute("errorMsg", "Support desk is temporarily unavailable. Please try again shortly.");
        }

        model.addAttribute("userTickets", userTickets);
        return "support";
    }

    @PostMapping("/support/submit")
    public String submitTicket(
            @RequestParam String category,
            @RequestParam String subject,
            @RequestParam String message,
            @RequestParam(required = false) Long orderId,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        Map<String, Object> request = new HashMap<>();
        request.put("customerId", user.getProfileId());
        request.put("customerName", user.getFullName());
        request.put("customerEmail", user.getEmail());
        request.put("orderId", orderId);
        request.put("category", category);
        request.put("subject", subject);
        request.put("message", message);

        try {
            ApiResponse<SupportTicketDto> resp = supportClient.createTicket(request);
            Long ticketId = resp != null && resp.getData() != null ? resp.getData().getTicketId() : null;
            log.info("New support ticket #{} submitted by user ID {}", ticketId, user.getProfileId());
            redirectAttributes.addFlashAttribute("successMsg", "Support Ticket #" + ticketId
                    + " submitted successfully! Our support desk will review it shortly.");
        } catch (Exception e) {
            log.error("Failed to submit support ticket for user {}: {}", user.getProfileId(), e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Could not submit your ticket right now. Please try again.");
        }
        return "redirect:/support";
    }

    // Admin Console: Dispute & Ticket Resolution Desk
    @GetMapping("/admin/tickets")
    public String adminTicketsDesk(
            @RequestParam(required = false, defaultValue = "ALL") String status,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn() || !sessionService.getCurrentUser().isAdmin()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Administrator privileges required.");
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();
        model.addAttribute("currentUser", user);
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("currentStatus", status.toUpperCase());

        List<SupportTicketDto> allTickets = Collections.emptyList();
        try {
            allTickets = unwrap(supportClient.getAllTickets(null));
        } catch (Exception e) {
            log.warn("Could not load support tickets for admin desk: {}", e.getMessage());
            model.addAttribute("errorMsg", "Support service is temporarily unavailable.");
        }

        List<SupportTicketDto> filtered = "ALL".equalsIgnoreCase(status)
                ? allTickets
                : allTickets.stream().filter(t -> status.equalsIgnoreCase(t.getStatus())).toList();

        model.addAttribute("tickets", filtered);
        model.addAttribute("openCount", allTickets.stream().filter(t -> "OPEN".equalsIgnoreCase(t.getStatus())).count());
        model.addAttribute("inProgressCount", allTickets.stream().filter(t -> "IN_PROGRESS".equalsIgnoreCase(t.getStatus())).count());
        model.addAttribute("resolvedCount", allTickets.stream().filter(t -> "RESOLVED".equalsIgnoreCase(t.getStatus())).count());

        return "admin/tickets";
    }

    @PostMapping("/admin/tickets/{ticketId}/respond")
    public String respondTicket(
            @PathVariable Long ticketId,
            @RequestParam String status,
            @RequestParam String adminResponse,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn() || !sessionService.getCurrentUser().isAdmin()) {
            return "redirect:/login";
        }

        try {
            Map<String, Object> request = new HashMap<>();
            request.put("status", status);
            request.put("adminResponse", adminResponse);
            supportClient.respond(ticketId, request);
            redirectAttributes.addFlashAttribute("successMsg",
                    "Support ticket #" + ticketId + " updated with status " + status.toUpperCase());
        } catch (Exception e) {
            log.error("Failed to update support ticket {}: {}", ticketId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Ticket #" + ticketId + " could not be updated.");
        }

        return "redirect:/admin/tickets";
    }
}
