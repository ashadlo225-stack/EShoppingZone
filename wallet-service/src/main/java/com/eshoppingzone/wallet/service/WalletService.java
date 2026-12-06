package com.eshoppingzone.wallet.service;

import com.eshoppingzone.wallet.dto.AddMoneyRequest;
import com.eshoppingzone.wallet.dto.PaymentRequest;
import com.eshoppingzone.wallet.dto.StatementResponse;
import com.eshoppingzone.wallet.dto.WalletResponse;

import java.math.BigDecimal;
import java.util.List;

public interface WalletService {
    WalletResponse createWallet(Long customerId);
    WalletResponse getWalletByCustomerId(Long customerId);
    WalletResponse addMoney(Long customerId, AddMoneyRequest request);
    WalletResponse pay(Long customerId, PaymentRequest request);
    WalletResponse refund(Long customerId, Long orderId, BigDecimal amount, String remarks);
    List<StatementResponse> getStatements(Long customerId);
    void deleteWallet(Long customerId);
}
