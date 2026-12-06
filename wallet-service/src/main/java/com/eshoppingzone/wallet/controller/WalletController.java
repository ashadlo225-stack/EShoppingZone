package com.eshoppingzone.wallet.controller;

import com.eshoppingzone.wallet.dto.*;
import com.eshoppingzone.wallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
@Tag(name = "E-Wallet", description = "Endpoints for digital wallet balance, add money, payments, refunds, and statement ledger")
public class WalletController {

    private final WalletService walletService;

    @PostMapping
    @Operation(summary = "Create an e-wallet for a customer")
    public ResponseEntity<ApiResponse<WalletResponse>> createWallet(@RequestParam Long customerId) {
        WalletResponse response = walletService.createWallet(customerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Wallet created", response));
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get wallet by customer ID")
    public ResponseEntity<ApiResponse<WalletResponse>> getWallet(@PathVariable Long customerId) {
        WalletResponse response = walletService.getWalletByCustomerId(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Wallet retrieved", response));
    }

    @PostMapping("/{customerId}/add-money")
    @Operation(summary = "Add money to wallet")
    public ResponseEntity<ApiResponse<WalletResponse>> addMoney(
            @PathVariable Long customerId,
            @Valid @RequestBody AddMoneyRequest request) {
        WalletResponse response = walletService.addMoney(customerId, request);
        return ResponseEntity.ok(ApiResponse.ok("Money added successfully", response));
    }

    @PostMapping("/{customerId}/pay")
    @Operation(summary = "Deduct money from wallet for order payment")
    public ResponseEntity<ApiResponse<WalletResponse>> pay(
            @PathVariable Long customerId,
            @Valid @RequestBody PaymentRequest request) {
        WalletResponse response = walletService.pay(customerId, request);
        return ResponseEntity.ok(ApiResponse.ok("Payment processed successfully", response));
    }

    @PostMapping("/{customerId}/refund")
    @Operation(summary = "Process a refund to customer wallet")
    public ResponseEntity<ApiResponse<WalletResponse>> refund(
            @PathVariable Long customerId,
            @RequestParam Long orderId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String remarks) {
        WalletResponse response = walletService.refund(customerId, orderId, amount, remarks);
        return ResponseEntity.ok(ApiResponse.ok("Refund processed successfully", response));
    }

    @GetMapping("/{customerId}/statements")
    @Operation(summary = "Get all transaction statements for a customer")
    public ResponseEntity<ApiResponse<List<StatementResponse>>> getStatements(@PathVariable Long customerId) {
        List<StatementResponse> statements = walletService.getStatements(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Statements retrieved", statements));
    }

    @DeleteMapping("/{customerId}")
    @Operation(summary = "Delete customer wallet")
    public ResponseEntity<ApiResponse<Void>> deleteWallet(@PathVariable Long customerId) {
        walletService.deleteWallet(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Wallet deleted", null));
    }
}
