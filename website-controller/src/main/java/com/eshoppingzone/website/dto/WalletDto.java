package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Getter
@Setter
@Builder
public class WalletDto {
    private Long walletId;
    private Long customerId;
    private BigDecimal currentBalance;
    private List<StatementDto> statements;

    public WalletDto() {}

    public WalletDto(Long walletId, Long customerId, BigDecimal currentBalance, List<StatementDto> statements) {
        this.walletId = walletId;
        this.customerId = customerId;
        this.currentBalance = currentBalance;
        this.statements = statements;
    }

    public Long getWalletId() { return walletId; }
    public void setWalletId(Long walletId) { this.walletId = walletId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public BigDecimal getCurrentBalance() { return currentBalance; }
    public void setCurrentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; }

    public List<StatementDto> getStatements() { return statements != null ? statements : new ArrayList<>(); }
    public void setStatements(List<StatementDto> statements) { this.statements = statements; }

    public static WalletDtoBuilder builder() {
        return new WalletDtoBuilder();
    }

    public static class WalletDtoBuilder {
        private Long walletId;
        private Long customerId;
        private BigDecimal currentBalance;
        private List<StatementDto> statements = new ArrayList<>();

        public WalletDtoBuilder walletId(Long walletId) { this.walletId = walletId; return this; }
        public WalletDtoBuilder customerId(Long customerId) { this.customerId = customerId; return this; }
        public WalletDtoBuilder currentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; return this; }
        public WalletDtoBuilder statements(List<StatementDto> statements) { this.statements = statements; return this; }

        public WalletDto build() {
            return new WalletDto(walletId, customerId, currentBalance, statements);
        }
    }
}
