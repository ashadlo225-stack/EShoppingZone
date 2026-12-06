package com.eshoppingzone.website.dto;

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
public class CreateRefundRequest {
    private Long orderId;
    private Long customerId;
    private BigDecimal amount;
    private String reason;
    private String comments;

    public CreateRefundRequest() {}

    public CreateRefundRequest(Long orderId, Long customerId, BigDecimal amount, String reason, String comments) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.amount = amount;
        this.reason = reason;
        this.comments = comments;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public static CreateRefundRequestBuilder builder() {
        return new CreateRefundRequestBuilder();
    }

    public static class CreateRefundRequestBuilder {
        private Long orderId;
        private Long customerId;
        private BigDecimal amount;
        private String reason;
        private String comments;

        public CreateRefundRequestBuilder orderId(Long orderId) { this.orderId = orderId; return this; }
        public CreateRefundRequestBuilder customerId(Long customerId) { this.customerId = customerId; return this; }
        public CreateRefundRequestBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public CreateRefundRequestBuilder reason(String reason) { this.reason = reason; return this; }
        public CreateRefundRequestBuilder comments(String comments) { this.comments = comments; return this; }

        public CreateRefundRequest build() {
            return new CreateRefundRequest(orderId, customerId, amount, reason, comments);
        }
    }
}
