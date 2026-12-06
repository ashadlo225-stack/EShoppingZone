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
public class OrderReportRow {
    private Long orderId;
    private String customerName;
    private String customerEmail;
    private String merchantName;
    private String orderDate;
    private BigDecimal amount;
    private String paymentStatus;
    private String orderStatus;
    private String deliveryStatus;
    private String paymentMode;

    public OrderReportRow() {}

    public OrderReportRow(Long orderId, String customerName, String customerEmail, String merchantName, String orderDate, BigDecimal amount, String paymentStatus, String orderStatus, String deliveryStatus, String paymentMode) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.merchantName = merchantName;
        this.orderDate = orderDate;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
        this.orderStatus = orderStatus;
        this.deliveryStatus = deliveryStatus;
        this.paymentMode = paymentMode;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }

    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public String getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public static OrderReportRowBuilder builder() {
        return new OrderReportRowBuilder();
    }

    public static class OrderReportRowBuilder {
        private Long orderId;
        private String customerName;
        private String customerEmail;
        private String merchantName;
        private String orderDate;
        private BigDecimal amount;
        private String paymentStatus;
        private String orderStatus;
        private String deliveryStatus;
        private String paymentMode;

        public OrderReportRowBuilder orderId(Long orderId) { this.orderId = orderId; return this; }
        public OrderReportRowBuilder customerName(String customerName) { this.customerName = customerName; return this; }
        public OrderReportRowBuilder customerEmail(String customerEmail) { this.customerEmail = customerEmail; return this; }
        public OrderReportRowBuilder merchantName(String merchantName) { this.merchantName = merchantName; return this; }
        public OrderReportRowBuilder orderDate(String orderDate) { this.orderDate = orderDate; return this; }
        public OrderReportRowBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public OrderReportRowBuilder paymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; return this; }
        public OrderReportRowBuilder orderStatus(String orderStatus) { this.orderStatus = orderStatus; return this; }
        public OrderReportRowBuilder deliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; return this; }
        public OrderReportRowBuilder paymentMode(String paymentMode) { this.paymentMode = paymentMode; return this; }

        public OrderReportRow build() {
            return new OrderReportRow(orderId, customerName, customerEmail, merchantName, orderDate, amount, paymentStatus, orderStatus, deliveryStatus, paymentMode);
        }
    }
}
