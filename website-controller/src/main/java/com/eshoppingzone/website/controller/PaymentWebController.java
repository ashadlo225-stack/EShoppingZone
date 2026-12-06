package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.*;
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
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class PaymentWebController {

    private static final Logger log = LoggerFactory.getLogger(PaymentWebController.class);

    private final OrderClient orderClient;
    private final WalletClient walletClient;
    private final ProductClient productClient;
    private final CartClient cartClient;
    private final ProfileClient profileClient;
    private final WebSessionService sessionService;

    @GetMapping("/transactions")
    public String viewTransactions(Model model, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please sign in to view your transaction history.");
            return "redirect:/login?redirect=/transactions";
        }

        Long customerId = sessionService.getCurrentProfileId();
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        // Fetch Wallet Balance & Statement History
        try {
            ApiResponse<WalletDto> walletResp = walletClient.getWallet(customerId);
            if (walletResp != null && walletResp.isSuccess() && walletResp.getData() != null) {
                model.addAttribute("wallet", walletResp.getData());
                model.addAttribute("statements", walletResp.getData().getStatements() != null
                        ? walletResp.getData().getStatements()
                        : new ArrayList<>());
            } else {
                model.addAttribute("wallet", WalletDto.builder().currentBalance(BigDecimal.ZERO).build());
                model.addAttribute("statements", new ArrayList<>());
            }
        } catch (Exception e) {
            log.warn("Wallet statement error: {}", e.getMessage());
            model.addAttribute("wallet", WalletDto.builder().currentBalance(BigDecimal.ZERO).build());
            model.addAttribute("statements", new ArrayList<>());
        }

        // Fetch Customer Orders to cross-reference transactions
        try {
            ApiResponse<List<OrderDto>> orderResp = orderClient.getOrdersByCustomer(customerId);
            if (orderResp != null && orderResp.isSuccess() && orderResp.getData() != null) {
                model.addAttribute("orders", orderResp.getData());
            } else {
                model.addAttribute("orders", new ArrayList<>());
            }
        } catch (Exception e) {
            model.addAttribute("orders", new ArrayList<>());
        }

        return "transactions";
    }

    @GetMapping("/payment/status/{orderId}")
    public String paymentStatus(@PathVariable Long orderId, Model model, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please sign in to view payment status.");
            return "redirect:/login";
        }

        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        try {
            ApiResponse<OrderDto> orderResp = orderClient.getOrderById(orderId);
            if (orderResp != null && orderResp.isSuccess() && orderResp.getData() != null) {
                OrderDto order = orderResp.getData();
                model.addAttribute("order", order);
                model.addAttribute("transactionRef", "TXN_" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
                return "payment-status";
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Order not found.");
                return "redirect:/orders";
            }
        } catch (Exception e) {
            log.error("Error retrieving order for payment status: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Unable to load payment details.");
            return "redirect:/orders";
        }
    }

    @GetMapping("/payment/failure")
    public String paymentFailure(
            @RequestParam(required = false, defaultValue = "Card transaction declined by bank.") String reason,
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) BigDecimal amount,
            Model model) {

        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", sessionService.isLoggedIn());
        model.addAttribute("failureReason", reason);
        model.addAttribute("orderId", orderId);
        model.addAttribute("amount", amount != null ? amount : BigDecimal.valueOf(0.00));
        model.addAttribute("errorRef", "ERR_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        return "payment-failure";
    }
}
