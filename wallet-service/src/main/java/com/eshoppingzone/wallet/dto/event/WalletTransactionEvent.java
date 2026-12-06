package com.eshoppingzone.wallet.dto.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletTransactionEvent implements Serializable {
    private String eventType;
    private Long customerId;
    private String transactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
