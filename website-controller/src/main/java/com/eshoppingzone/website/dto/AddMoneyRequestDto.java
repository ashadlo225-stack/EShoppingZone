package com.eshoppingzone.website.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Data
@Getter
@Setter
@Builder
public class AddMoneyRequestDto {

    @NotNull(message = "Deposit amount is required")
    @DecimalMin(value = "1.00", message = "Minimum deposit amount is 1.00")
    private BigDecimal amount;

    private String remarks;

    public AddMoneyRequestDto() {}

    public AddMoneyRequestDto(BigDecimal amount, String remarks) {
        this.amount = amount;
        this.remarks = remarks;
    }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public static AddMoneyRequestDtoBuilder builder() {
        return new AddMoneyRequestDtoBuilder();
    }

    public static class AddMoneyRequestDtoBuilder {
        private BigDecimal amount;
        private String remarks;

        public AddMoneyRequestDtoBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public AddMoneyRequestDtoBuilder remarks(String remarks) { this.remarks = remarks; return this; }

        public AddMoneyRequestDto build() {
            return new AddMoneyRequestDto(amount, remarks);
        }
    }
}
