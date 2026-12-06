package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.StatementDto;
import com.eshoppingzone.website.dto.WalletDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(name = "admin-wallet-client", url = "${services.wallet-service.url:http://localhost:8085}")
public interface AdminWalletClient {

    @GetMapping("/api/admin/wallets")
    ApiResponse<List<WalletDto>> getAllWallets();

    @GetMapping("/api/admin/wallets/{customerId}")
    ApiResponse<WalletDto> getWalletByCustomerId(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/admin/wallets/{customerId}/statements")
    ApiResponse<List<StatementDto>> getStatements(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/admin/transactions")
    ApiResponse<List<StatementDto>> getAllTransactions(
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "customerId", required = false) Long customerId);

    @PostMapping("/api/admin/wallets/{customerId}/refund")
    ApiResponse<WalletDto> refund(
            @PathVariable("customerId") Long customerId,
            @RequestParam("orderId") Long orderId,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam(value = "remarks", required = false) String remarks);
}
