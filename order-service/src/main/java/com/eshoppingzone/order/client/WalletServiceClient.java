package com.eshoppingzone.order.client;

import com.eshoppingzone.order.dto.ApiResponse;
import com.eshoppingzone.order.dto.client.WalletDto;
import com.eshoppingzone.order.dto.client.WalletPaymentRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "wallet-service", url = "${services.wallet-service.url:http://localhost:8085}")
public interface WalletServiceClient {

    @GetMapping("/api/wallets/{customerId}")
    ApiResponse<WalletDto> getWallet(@PathVariable("customerId") Long customerId);

    @PostMapping("/api/wallets/{customerId}/pay")
    ApiResponse<WalletDto> pay(
            @PathVariable("customerId") Long customerId,
            @RequestBody WalletPaymentRequest request);

    @PostMapping("/api/wallets/{customerId}/refund")
    ApiResponse<WalletDto> refund(
            @PathVariable("customerId") Long customerId,
            @RequestParam("orderId") Long orderId,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam(value = "remarks", required = false) String remarks);
}
