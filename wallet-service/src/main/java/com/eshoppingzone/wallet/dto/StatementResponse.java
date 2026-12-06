package com.eshoppingzone.wallet.dto;

import com.eshoppingzone.wallet.entity.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatementResponse {
    private Long statementId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private LocalDateTime dateTime;
    private Long orderId;
    private String transactionRemarks;
}
