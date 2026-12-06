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
public class MerchantReportRow {
    private Long merchantId;
    private String merchantName;
    private String email;
    private Long totalProducts;
    private Long totalOrders;
    private BigDecimal totalSales;
    private String status;

    public MerchantReportRow() {}

    public MerchantReportRow(Long merchantId, String merchantName, String email, Long totalProducts, Long totalOrders, BigDecimal totalSales, String status) {
        this.merchantId = merchantId;
        this.merchantName = merchantName;
        this.email = email;
        this.totalProducts = totalProducts;
        this.totalOrders = totalOrders;
        this.totalSales = totalSales;
        this.status = status;
    }

    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }

    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(Long totalProducts) { this.totalProducts = totalProducts; }

    public Long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }

    public BigDecimal getTotalSales() { return totalSales; }
    public void setTotalSales(BigDecimal totalSales) { this.totalSales = totalSales; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public static MerchantReportRowBuilder builder() {
        return new MerchantReportRowBuilder();
    }

    public static class MerchantReportRowBuilder {
        private Long merchantId;
        private String merchantName;
        private String email;
        private Long totalProducts;
        private Long totalOrders;
        private BigDecimal totalSales;
        private String status;

        public MerchantReportRowBuilder merchantId(Long merchantId) { this.merchantId = merchantId; return this; }
        public MerchantReportRowBuilder merchantName(String merchantName) { this.merchantName = merchantName; return this; }
        public MerchantReportRowBuilder email(String email) { this.email = email; return this; }
        public MerchantReportRowBuilder totalProducts(Long totalProducts) { this.totalProducts = totalProducts; return this; }
        public MerchantReportRowBuilder totalOrders(Long totalOrders) { this.totalOrders = totalOrders; return this; }
        public MerchantReportRowBuilder totalSales(BigDecimal totalSales) { this.totalSales = totalSales; return this; }
        public MerchantReportRowBuilder status(String status) { this.status = status; return this; }

        public MerchantReportRow build() {
            return new MerchantReportRow(merchantId, merchantName, email, totalProducts, totalOrders, totalSales, status);
        }
    }
}
