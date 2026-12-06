package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Getter
@Setter
@Builder
public class StatementDto {
    private Long statementId;
    private String transactionType;
    private BigDecimal amount;
    private LocalDateTime dateTime;
    private Long orderId;
    private String transactionRemarks;

    public Long getStatementId() { return statementId; }
    public void setStatementId(Long statementId) { this.statementId = statementId; }

    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getTransactionRemarks() { return transactionRemarks; }
    public void setTransactionRemarks(String transactionRemarks) { this.transactionRemarks = transactionRemarks; }

    public static StatementDtoBuilder builder() {
        return new StatementDtoBuilder();
    }

    public static class StatementDtoBuilder {
        private Long statementId;
        private String transactionType;
        private BigDecimal amount;
        private LocalDateTime dateTime;
        private Long orderId;
        private String transactionRemarks;

        public StatementDtoBuilder statementId(Long statementId) { this.statementId = statementId; return this; }
        public StatementDtoBuilder transactionType(String transactionType) { this.transactionType = transactionType; return this; }
        public StatementDtoBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public StatementDtoBuilder dateTime(LocalDateTime dateTime) { this.dateTime = dateTime; return this; }
        public StatementDtoBuilder orderId(Long orderId) { this.orderId = orderId; return this; }
        public StatementDtoBuilder transactionRemarks(String transactionRemarks) { this.transactionRemarks = transactionRemarks; return this; }

        public StatementDto build() {
            return new StatementDto(statementId, transactionType, amount, dateTime, orderId, transactionRemarks);
        }
    }
}
