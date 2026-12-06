package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.AddMoneyRequestDto;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.StatementDto;
import com.eshoppingzone.website.dto.WalletDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "wallet-client", url = "${services.wallet-service.url:http://localhost:8085}")
public interface WalletClient {

    @GetMapping("/api/wallets/{customerId}")
    ApiResponse<WalletDto> getWallet(@PathVariable("customerId") Long customerId);

    @PostMapping("/api/wallets/{customerId}/add-money")
    ApiResponse<WalletDto> addMoney(
            @PathVariable("customerId") Long customerId,
            @RequestBody AddMoneyRequestDto request);

    @GetMapping("/api/wallets/{customerId}/statements")
    ApiResponse<List<StatementDto>> getStatements(@PathVariable("customerId") Long customerId);
}
