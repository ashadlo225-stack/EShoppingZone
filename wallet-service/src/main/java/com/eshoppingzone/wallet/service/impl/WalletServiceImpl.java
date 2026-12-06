package com.eshoppingzone.wallet.service.impl;

import com.eshoppingzone.wallet.dto.AddMoneyRequest;
import com.eshoppingzone.wallet.dto.PaymentRequest;
import com.eshoppingzone.wallet.dto.StatementResponse;
import com.eshoppingzone.wallet.dto.WalletResponse;
import com.eshoppingzone.wallet.dto.event.PaymentFailedEvent;
import com.eshoppingzone.wallet.dto.event.PaymentSuccessfulEvent;
import com.eshoppingzone.wallet.dto.event.WalletTransactionEvent;
import com.eshoppingzone.wallet.entity.EWallet;
import com.eshoppingzone.wallet.entity.Statement;
import com.eshoppingzone.wallet.entity.TransactionType;
import com.eshoppingzone.wallet.exception.InsufficientBalanceException;
import com.eshoppingzone.wallet.exception.InvalidRequestException;
import com.eshoppingzone.wallet.exception.ResourceNotFoundException;
import com.eshoppingzone.wallet.mapper.WalletMapper;
import com.eshoppingzone.wallet.messaging.WalletEventProducer;
import com.eshoppingzone.wallet.repository.StatementRepository;
import com.eshoppingzone.wallet.repository.WalletRepository;
import com.eshoppingzone.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private static final Logger log = LoggerFactory.getLogger(WalletServiceImpl.class);

    private final WalletRepository walletRepository;
    private final StatementRepository statementRepository;
    private final WalletMapper walletMapper;
    private final WalletEventProducer eventProducer;

    private EWallet getOrCreateWallet(Long customerId) {
        return walletRepository.findByCustomerId(customerId)
                .orElseGet(() -> {
                    log.info("Creating new wallet for customer ID: {}", customerId);
                    EWallet wallet = EWallet.builder()
                            .customerId(customerId)
                            .currentBalance(new BigDecimal("10000.00")) // Welcome gift of ₹10,000.00 to every new customer!
                            .build();

                    Statement welcomeStatement = Statement.builder()
                            .transactionType(TransactionType.WALLET_TOPUP)
                            .amount(new BigDecimal("10000.00"))
                            .dateTime(LocalDateTime.now())
                            .transactionRemarks("Welcome Bonus Credit (₹10,000)")
                            .build();

                    wallet.addStatement(welcomeStatement);
                    return walletRepository.save(wallet);
                });
    }

    @Override
    @Transactional
    public WalletResponse createWallet(Long customerId) {
        if (walletRepository.existsByCustomerId(customerId)) {
            throw new InvalidRequestException("Wallet already exists for customer ID: " + customerId);
        }
        EWallet wallet = getOrCreateWallet(customerId);
        return walletMapper.toWalletResponse(wallet);
    }

    @Override
    @Transactional
    public WalletResponse getWalletByCustomerId(Long customerId) {
        EWallet wallet = getOrCreateWallet(customerId);
        return walletMapper.toWalletResponse(wallet);
    }

    @Override
    @Transactional
    public WalletResponse addMoney(Long customerId, AddMoneyRequest request) {
        log.info("Adding {} to wallet for customer ID: {}", request.getAmount(), customerId);

        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Deposit amount must be greater than zero");
        }

        EWallet wallet = getOrCreateWallet(customerId);
        wallet.setCurrentBalance(wallet.getCurrentBalance().add(request.getAmount()));

        Statement statement = Statement.builder()
                .transactionType(TransactionType.WALLET_TOPUP)
                .amount(request.getAmount())
                .dateTime(LocalDateTime.now())
                .transactionRemarks(request.getRemarks() != null ? request.getRemarks() : "Wallet Top-up via Direct Deposit")
                .build();

        wallet.addStatement(statement);
        EWallet savedWallet = walletRepository.save(wallet);

        eventProducer.publishWalletTransaction(WalletTransactionEvent.builder()
                .eventType("WALLET_TOPUP")
                .customerId(customerId)
                .transactionType("TOPUP")
                .amount(request.getAmount())
                .balanceAfter(savedWallet.getCurrentBalance())
                .build());

        log.info("Wallet top-up successful for customer ID: {}. New balance: {}", customerId, savedWallet.getCurrentBalance());
        return walletMapper.toWalletResponse(savedWallet);
    }

    @Override
    @Transactional
    public WalletResponse pay(Long customerId, PaymentRequest request) {
        log.info("Processing payment of {} for order ID: {} from customer ID: {}",
                request.getAmount(), request.getOrderId(), customerId);

        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Payment amount must be greater than zero");
        }

        EWallet wallet = getOrCreateWallet(customerId);

        if (wallet.getCurrentBalance().compareTo(request.getAmount()) < 0) {
            log.warn("Payment failed for customer ID: {}. Required: {}, Available: {}",
                    customerId, request.getAmount(), wallet.getCurrentBalance());

            eventProducer.publishPaymentFailed(PaymentFailedEvent.builder()
                    .eventType("PAYMENT_FAILED")
                    .orderId(request.getOrderId())
                    .customerId(customerId)
                    .amount(request.getAmount())
                    .reason("Insufficient wallet balance")
                    .build());

            throw new InsufficientBalanceException("Insufficient wallet balance. Current balance: " +
                    wallet.getCurrentBalance() + ", Required: " + request.getAmount());
        }

        wallet.setCurrentBalance(wallet.getCurrentBalance().subtract(request.getAmount()));

        Statement statement = Statement.builder()
                .transactionType(TransactionType.ORDER_PAYMENT)
                .amount(request.getAmount())
                .dateTime(LocalDateTime.now())
                .orderId(request.getOrderId())
                .transactionRemarks(request.getRemarks() != null ? request.getRemarks() : "Payment for Order #" + request.getOrderId())
                .build();

        wallet.addStatement(statement);
        EWallet savedWallet = walletRepository.save(wallet);

        // Find the saved statement ID
        Long statementId = savedWallet.getStatements().get(savedWallet.getStatements().size() - 1).getStatementId();

        eventProducer.publishPaymentSuccessful(PaymentSuccessfulEvent.builder()
                .eventType("PAYMENT_SUCCESSFUL")
                .orderId(request.getOrderId())
                .customerId(customerId)
                .amountPaid(request.getAmount())
                .statementId(statementId)
                .build());

        log.info("Payment successful for customer ID: {}. Remaining balance: {}", customerId, savedWallet.getCurrentBalance());
        return walletMapper.toWalletResponse(savedWallet);
    }

    @Override
    @Transactional
    public WalletResponse refund(Long customerId, Long orderId, BigDecimal amount, String remarks) {
        log.info("Processing refund of {} for order ID: {} to customer ID: {}", amount, orderId, customerId);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Refund amount must be greater than zero");
        }

        EWallet wallet = getOrCreateWallet(customerId);
        wallet.setCurrentBalance(wallet.getCurrentBalance().add(amount));

        Statement statement = Statement.builder()
                .transactionType(TransactionType.REFUND)
                .amount(amount)
                .dateTime(LocalDateTime.now())
                .orderId(orderId)
                .transactionRemarks(remarks != null ? remarks : "Refund for Order #" + orderId)
                .build();

        wallet.addStatement(statement);
        EWallet savedWallet = walletRepository.save(wallet);
        log.info("Refund applied for order ID: {}. New balance: {}", orderId, savedWallet.getCurrentBalance());
        return walletMapper.toWalletResponse(savedWallet);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StatementResponse> getStatements(Long customerId) {
        EWallet wallet = walletRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for customer ID: " + customerId));

        return statementRepository.findByWalletWalletIdOrderByDateTimeDesc(wallet.getWalletId())
                .stream()
                .map(walletMapper::toStatementResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteWallet(Long customerId) {
        EWallet wallet = walletRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for customer ID: " + customerId));
        walletRepository.delete(wallet);
        log.info("Wallet deleted for customer ID: {}", customerId);
    }
}
