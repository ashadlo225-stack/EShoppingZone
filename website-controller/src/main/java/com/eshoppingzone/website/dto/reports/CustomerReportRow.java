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
public class CustomerReportRow {
    private Long customerId;
    private String customerName;
    private String email;
    private String phone;
    private Long totalOrders;
    private BigDecimal totalSpent;
    private String status;
    private String registeredDate;

    public CustomerReportRow() {}

    public CustomerReportRow(Long customerId, String customerName, String email, String phone, Long totalOrders, BigDecimal totalSpent, String status, String registeredDate) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.email = email;
        this.phone = phone;
        this.totalOrders = totalOrders;
        this.totalSpent = totalSpent;
        this.status = status;
        this.registeredDate = registeredDate;
    }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }

    public BigDecimal getTotalSpent() { return totalSpent; }
    public void setTotalSpent(BigDecimal totalSpent) { this.totalSpent = totalSpent; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRegisteredDate() { return registeredDate; }
    public void setRegisteredDate(String registeredDate) { this.registeredDate = registeredDate; }

    public static CustomerReportRowBuilder builder() {
        return new CustomerReportRowBuilder();
    }

    public static class CustomerReportRowBuilder {
        private Long customerId;
        private String customerName;
        private String email;
        private String phone;
        private Long totalOrders;
        private BigDecimal totalSpent;
        private String status;
        private String registeredDate;

        public CustomerReportRowBuilder customerId(Long customerId) { this.customerId = customerId; return this; }
        public CustomerReportRowBuilder customerName(String customerName) { this.customerName = customerName; return this; }
        public CustomerReportRowBuilder email(String email) { this.email = email; return this; }
        public CustomerReportRowBuilder phone(String phone) { this.phone = phone; return this; }
        public CustomerReportRowBuilder totalOrders(Long totalOrders) { this.totalOrders = totalOrders; return this; }
        public CustomerReportRowBuilder totalSpent(BigDecimal totalSpent) { this.totalSpent = totalSpent; return this; }
        public CustomerReportRowBuilder status(String status) { this.status = status; return this; }
        public CustomerReportRowBuilder registeredDate(String registeredDate) { this.registeredDate = registeredDate; return this; }

        public CustomerReportRow build() {
            return new CustomerReportRow(customerId, customerName, email, phone, totalOrders, totalSpent, status, registeredDate);
        }
    }
}
