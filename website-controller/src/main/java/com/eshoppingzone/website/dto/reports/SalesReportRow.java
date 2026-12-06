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
public class SalesReportRow {
    private String date;
    private Long ordersCount;
    private Long productsSold;
    private BigDecimal grossSales;
    private BigDecimal discounts;
    private BigDecimal netSales;
    private String paymentStatus;

    public SalesReportRow() {}

    public SalesReportRow(String date, Long ordersCount, Long productsSold, BigDecimal grossSales, BigDecimal discounts, BigDecimal netSales, String paymentStatus) {
        this.date = date;
        this.ordersCount = ordersCount;
        this.productsSold = productsSold;
        this.grossSales = grossSales;
        this.discounts = discounts;
        this.netSales = netSales;
        this.paymentStatus = paymentStatus;
    }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public Long getOrdersCount() { return ordersCount; }
    public void setOrdersCount(Long ordersCount) { this.ordersCount = ordersCount; }

    public Long getProductsSold() { return productsSold; }
    public void setProductsSold(Long productsSold) { this.productsSold = productsSold; }

    public BigDecimal getGrossSales() { return grossSales; }
    public void setGrossSales(BigDecimal grossSales) { this.grossSales = grossSales; }

    public BigDecimal getDiscounts() { return discounts; }
    public void setDiscounts(BigDecimal discounts) { this.discounts = discounts; }

    public BigDecimal getNetSales() { return netSales; }
    public void setNetSales(BigDecimal netSales) { this.netSales = netSales; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public static SalesReportRowBuilder builder() {
        return new SalesReportRowBuilder();
    }

    public static class SalesReportRowBuilder {
        private String date;
        private Long ordersCount;
        private Long productsSold;
        private BigDecimal grossSales;
        private BigDecimal discounts;
        private BigDecimal netSales;
        private String paymentStatus;

        public SalesReportRowBuilder date(String date) { this.date = date; return this; }
        public SalesReportRowBuilder ordersCount(Long ordersCount) { this.ordersCount = ordersCount; return this; }
        public SalesReportRowBuilder productsSold(Long productsSold) { this.productsSold = productsSold; return this; }
        public SalesReportRowBuilder grossSales(BigDecimal grossSales) { this.grossSales = grossSales; return this; }
        public SalesReportRowBuilder discounts(BigDecimal discounts) { this.discounts = discounts; return this; }
        public SalesReportRowBuilder netSales(BigDecimal netSales) { this.netSales = netSales; return this; }
        public SalesReportRowBuilder paymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; return this; }

        public SalesReportRow build() {
            return new SalesReportRow(date, ordersCount, productsSold, grossSales, discounts, netSales, paymentStatus);
        }
    }
}
