package com.eshoppingzone.wallet.controller;

import com.eshoppingzone.wallet.dto.ApiResponse;
import com.eshoppingzone.wallet.dto.StatementResponse;
import com.eshoppingzone.wallet.dto.WalletResponse;
import com.eshoppingzone.wallet.entity.EWallet;
import com.eshoppingzone.wallet.entity.Statement;
import com.eshoppingzone.wallet.entity.TransactionType;
import com.eshoppingzone.wallet.mapper.WalletMapper;
import com.eshoppingzone.wallet.repository.StatementRepository;
import com.eshoppingzone.wallet.repository.WalletRepository;
import com.eshoppingzone.wallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Wallet APIs", description = "Administration of Digital Wallets, Transactions Ledger, and Controlled Refunds")
public class AdminWalletController {

    private final WalletRepository walletRepository;
    private final StatementRepository statementRepository;
    private final WalletMapper walletMapper;
    private final WalletService walletService;

    @GetMapping("/wallets")
    @Operation(summary = "Get all customer digital wallets")
    public ResponseEntity<ApiResponse<List<WalletResponse>>> getAllWallets() {
        List<EWallet> wallets = walletRepository.findAll();
        List<WalletResponse> responses = wallets.stream()
                .map(walletMapper::toWalletResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("Wallets retrieved", responses));
    }

    @GetMapping("/wallets/{customerId}")
    @Operation(summary = "Get wallet by customer ID")
    public ResponseEntity<ApiResponse<WalletResponse>> getWalletByCustomerId(@PathVariable Long customerId) {
        WalletResponse response = walletService.getWalletByCustomerId(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Wallet retrieved", response));
    }

    @GetMapping("/wallets/{customerId}/statements")
    @Operation(summary = "Get statement history for a customer")
    public ResponseEntity<ApiResponse<List<StatementResponse>>> getCustomerStatements(@PathVariable Long customerId) {
        List<StatementResponse> statements = walletService.getStatements(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Customer statements retrieved", statements));
    }

    @GetMapping("/transactions")
    @Operation(summary = "Get all platform transactions with filters")
    public ResponseEntity<ApiResponse<List<StatementResponse>>> getAllTransactions(
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "customerId", required = false) Long customerId) {
        List<Statement> statements = statementRepository.findAll();
        if (type != null && !type.isBlank()) {
            statements = statements.stream()
                    .filter(s -> s.getTransactionType() != null && s.getTransactionType().name().equalsIgnoreCase(type))
                    .collect(Collectors.toList());
        }
        if (customerId != null) {
            statements = statements.stream()
                    .filter(s -> s.getWallet() != null && customerId.equals(s.getWallet().getCustomerId()))
                    .collect(Collectors.toList());
        }
        List<StatementResponse> responses = statements.stream()
                .map(walletMapper::toStatementResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("Transactions retrieved", responses));
    }

    @PostMapping("/wallets/{customerId}/refund")
    @Operation(summary = "Process administrative refund to customer wallet")
    public ResponseEntity<ApiResponse<WalletResponse>> processRefund(
            @PathVariable Long customerId,
            @RequestParam Long orderId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String remarks) {
        WalletResponse response = walletService.refund(customerId, orderId, amount, remarks != null ? remarks : "Admin Authorized Refund");
        return ResponseEntity.ok(ApiResponse.ok("Refund processed successfully to customer wallet", response));
    }
}
