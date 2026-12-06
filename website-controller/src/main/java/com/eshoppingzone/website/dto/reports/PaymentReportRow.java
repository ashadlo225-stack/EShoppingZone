package com.eshoppingzone.website.dto.reports;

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
public class PaymentReportRow {
    private Long paymentId;
    private Long orderId;
    private String customerName;
    private BigDecimal amount;
    private String paymentMethod;
    private String transactionDate;
    private String paymentStatus;
    private String transactionId;

    public PaymentReportRow() {}

    public PaymentReportRow(Long paymentId, Long orderId, String customerName, BigDecimal amount, String paymentMethod, String transactionDate, String paymentStatus, String transactionId) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.customerName = customerName;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.transactionDate = transactionDate;
        this.paymentStatus = paymentStatus;
        this.transactionId = transactionId;
    }

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionDate() { return transactionDate; }
    public void setTransactionDate(String transactionDate) { this.transactionDate = transactionDate; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public static PaymentReportRowBuilder builder() {
        return new PaymentReportRowBuilder();
    }

    public static class PaymentReportRowBuilder {
        private Long paymentId;
        private Long orderId;
        private String customerName;
        private BigDecimal amount;
        private String paymentMethod;
        private String transactionDate;
        private String paymentStatus;
        private String transactionId;

        public PaymentReportRowBuilder paymentId(Long paymentId) { this.paymentId = paymentId; return this; }
        public PaymentReportRowBuilder orderId(Long orderId) { this.orderId = orderId; return this; }
        public PaymentReportRowBuilder customerName(String customerName) { this.customerName = customerName; return this; }
        public PaymentReportRowBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public PaymentReportRowBuilder paymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; return this; }
        public PaymentReportRowBuilder transactionDate(String transactionDate) { this.transactionDate = transactionDate; return this; }
        public PaymentReportRowBuilder paymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; return this; }
        public PaymentReportRowBuilder transactionId(String transactionId) { this.transactionId = transactionId; return this; }

        public PaymentReportRow build() {
            return new PaymentReportRow(paymentId, orderId, customerName, amount, paymentMethod, transactionDate, paymentStatus, transactionId);
        }
    }
}
