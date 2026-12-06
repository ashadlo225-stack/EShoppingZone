package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.WalletClient;
import com.eshoppingzone.website.dto.AddMoneyRequestDto;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.StatementDto;
import com.eshoppingzone.website.dto.WalletDto;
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
@RequestMapping("/wallet")
@RequiredArgsConstructor
public class WalletWebController {

    private static final Logger log = LoggerFactory.getLogger(WalletWebController.class);

    private final WalletClient walletClient;
    private final WebSessionService sessionService;

    @GetMapping
    public String viewWallet(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model, 
            RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please sign in to view your wallet.");
            return "redirect:/login?redirect=/wallet";
        }

        if (sessionService.getCurrentUser() != null && sessionService.getCurrentUser().isAdmin()) {
            redirectAttributes.addFlashAttribute("infoMsg", "Digital wallet oversight is managed via the Administrator Hub.");
            return "redirect:/admin";
        }

        Long customerId = sessionService.getCurrentProfileId();
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        List<StatementDto> rawStatements = new ArrayList<>();
        try {
            ApiResponse<WalletDto> response = walletClient.getWallet(customerId);
            if (response != null && response.isSuccess() && response.getData() != null) {
                WalletDto wallet = response.getData();
                if (wallet.getStatements() != null) {
                    rawStatements = wallet.getStatements();
                }
                model.addAttribute("wallet", wallet);
            }
        } catch (Exception e) {
            log.error("Failed to fetch wallet for customer {}: {}", customerId, e.getMessage());
            model.addAttribute("errorMsg", "Wallet service is currently unavailable.");
        }

        com.eshoppingzone.website.dto.PagedResponse<StatementDto> pagedStatements = 
                com.eshoppingzone.website.dto.PagedResponse.of(rawStatements, page, size);

        model.addAttribute("pagedStatements", pagedStatements);
        model.addAttribute("statements", pagedStatements.getContent());
        model.addAttribute("addMoneyRequest", new AddMoneyRequestDto());
        return "wallet";
    }

    @GetMapping("/add-money")
    public String addMoneyPage(Model model, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        Long customerId = sessionService.getCurrentProfileId();
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        try {
            ApiResponse<WalletDto> response = walletClient.getWallet(customerId);
            if (response != null && response.isSuccess()) {
                model.addAttribute("wallet", response.getData());
            }
        } catch (Exception ignored) {}

        model.addAttribute("addMoneyRequest", new AddMoneyRequestDto());
        return "wallet-add-money";
    }

    @PostMapping("/add-money")
    public String processAddMoney(
            @ModelAttribute("addMoneyRequest") AddMoneyRequestDto request,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        Long customerId = sessionService.getCurrentProfileId();
        try {
            ApiResponse<WalletDto> response = walletClient.addMoney(customerId, request);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Successfully credited " + request.getAmount() + " to your e-wallet!");
                return "redirect:/wallet";
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Top-up failed: " + (response != null ? response.getMessage() : ""));
            }
        } catch (Exception e) {
            log.error("Add money failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Deposit transaction failed: " + e.getMessage());
        }
        return "redirect:/wallet/add-money";
    }

    @GetMapping("/statements")
    public String viewStatements(Model model, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        Long customerId = sessionService.getCurrentProfileId();
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        List<StatementDto> statements = new ArrayList<>();
        try {
            ApiResponse<List<StatementDto>> response = walletClient.getStatements(customerId);
            if (response != null && response.isSuccess() && response.getData() != null) {
                statements = response.getData();
            }
        } catch (Exception e) {
            log.error("Failed to fetch statements: {}", e.getMessage());
        }
        model.addAttribute("statements", statements);
        return "statements";
    }
}
