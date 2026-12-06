package com.eshoppingzone.wallet.service;

import com.eshoppingzone.wallet.dto.AddMoneyRequest;
import com.eshoppingzone.wallet.dto.PaymentRequest;
import com.eshoppingzone.wallet.dto.WalletResponse;
import com.eshoppingzone.wallet.entity.EWallet;
import com.eshoppingzone.wallet.entity.Statement;
import com.eshoppingzone.wallet.exception.InsufficientBalanceException;
import com.eshoppingzone.wallet.mapper.WalletMapper;
import com.eshoppingzone.wallet.messaging.WalletEventProducer;
import com.eshoppingzone.wallet.repository.StatementRepository;
import com.eshoppingzone.wallet.repository.WalletRepository;
import com.eshoppingzone.wallet.service.impl.WalletServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private StatementRepository statementRepository;

    @Mock
    private WalletEventProducer eventProducer;

    @Spy
    private WalletMapper walletMapper = new WalletMapper();

    private WalletServiceImpl walletService;

    @BeforeEach
    void setUp() {
        walletService = new WalletServiceImpl(walletRepository, statementRepository, walletMapper, eventProducer);
    }

    @Test
    @DisplayName("Should add money to wallet successfully")
    void shouldAddMoneyToWallet() {
        Long customerId = 1L;
        EWallet wallet = EWallet.builder()
                .walletId(1L)
                .customerId(customerId)
                .currentBalance(new BigDecimal("100.00"))
                .statements(new ArrayList<>())
                .build();

        when(walletRepository.findByCustomerId(customerId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(EWallet.class))).thenAnswer(i -> i.getArgument(0));

        AddMoneyRequest request = AddMoneyRequest.builder()
                .amount(new BigDecimal("500.00"))
                .remarks("Salary Credit")
                .build();

        WalletResponse response = walletService.addMoney(customerId, request);

        assertNotNull(response);
        assertEquals(new BigDecimal("600.00"), response.getCurrentBalance());
        verify(walletRepository, times(1)).save(any(EWallet.class));
    }

    @Test
    @DisplayName("Should successfully process payment when balance is sufficient")
    void shouldProcessPayment() {
        Long customerId = 1L;
        EWallet wallet = EWallet.builder()
                .walletId(1L)
                .customerId(customerId)
                .currentBalance(new BigDecimal("1000.00"))
                .statements(new ArrayList<>())
                .build();

        when(walletRepository.findByCustomerId(customerId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(EWallet.class))).thenAnswer(i -> {
            EWallet w = i.getArgument(0);
            Statement lastStmt = w.getStatements().get(w.getStatements().size() - 1);
            lastStmt.setStatementId(99L);
            return w;
        });

        PaymentRequest request = PaymentRequest.builder()
                .amount(new BigDecimal("250.00"))
                .orderId(101L)
                .remarks("Order #101")
                .build();

        WalletResponse response = walletService.pay(customerId, request);

        assertNotNull(response);
        assertEquals(new BigDecimal("750.00"), response.getCurrentBalance());
        verify(eventProducer, times(1)).publishPaymentSuccessful(any());
    }

    @Test
    @DisplayName("Should throw InsufficientBalanceException when wallet has inadequate funds")
    void shouldThrowInsufficientBalance() {
        Long customerId = 1L;
        EWallet wallet = EWallet.builder()
                .walletId(1L)
                .customerId(customerId)
                .currentBalance(new BigDecimal("50.00"))
                .statements(new ArrayList<>())
                .build();

        when(walletRepository.findByCustomerId(customerId)).thenReturn(Optional.of(wallet));

        PaymentRequest request = PaymentRequest.builder()
                .amount(new BigDecimal("500.00"))
                .orderId(102L)
                .build();

        assertThrows(InsufficientBalanceException.class, () -> walletService.pay(customerId, request));
        verify(eventProducer, times(1)).publishPaymentFailed(any());
    }
}
