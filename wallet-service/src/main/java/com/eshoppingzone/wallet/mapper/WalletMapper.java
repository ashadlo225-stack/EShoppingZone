package com.eshoppingzone.wallet.mapper;

import com.eshoppingzone.wallet.dto.StatementResponse;
import com.eshoppingzone.wallet.dto.WalletResponse;
import com.eshoppingzone.wallet.entity.EWallet;
import com.eshoppingzone.wallet.entity.Statement;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class WalletMapper {

    public StatementResponse toStatementResponse(Statement statement) {
        if (statement == null) return null;
        return StatementResponse.builder()
                .statementId(statement.getStatementId())
                .transactionType(statement.getTransactionType())
                .amount(statement.getAmount())
                .dateTime(statement.getDateTime())
                .orderId(statement.getOrderId())
                .transactionRemarks(statement.getTransactionRemarks())
                .build();
    }

    public WalletResponse toWalletResponse(EWallet wallet) {
        if (wallet == null) return null;
        return WalletResponse.builder()
                .walletId(wallet.getWalletId())
                .customerId(wallet.getCustomerId())
                .currentBalance(wallet.getCurrentBalance())
                .statements(wallet.getStatements() != null
                        ? wallet.getStatements().stream().map(this::toStatementResponse).collect(Collectors.toList())
                        : null)
                .build();
    }
}
