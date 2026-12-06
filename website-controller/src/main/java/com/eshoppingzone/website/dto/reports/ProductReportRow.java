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
public class ProductReportRow {
    private Long productId;
    private String productName;
    private String merchantName;
    private String category;
    private BigDecimal price;
    private Integer stockQuantity;
    private Long unitsSold;
    private String status;
    private Double rating;

    public ProductReportRow() {}

    public ProductReportRow(Long productId, String productName, String merchantName, String category, BigDecimal price, Integer stockQuantity, Long unitsSold, String status, Double rating) {
        this.productId = productId;
        this.productName = productName;
        this.merchantName = merchantName;
        this.category = category;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.unitsSold = unitsSold;
        this.status = status;
        this.rating = rating;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public Long getUnitsSold() { return unitsSold; }
    public void setUnitsSold(Long unitsSold) { this.unitsSold = unitsSold; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public static ProductReportRowBuilder builder() {
        return new ProductReportRowBuilder();
    }

    public static class ProductReportRowBuilder {
        private Long productId;
        private String productName;
        private String merchantName;
        private String category;
        private BigDecimal price;
        private Integer stockQuantity;
        private Long unitsSold;
        private String status;
        private Double rating;

        public ProductReportRowBuilder productId(Long productId) { this.productId = productId; return this; }
        public ProductReportRowBuilder productName(String productName) { this.productName = productName; return this; }
        public ProductReportRowBuilder merchantName(String merchantName) { this.merchantName = merchantName; return this; }
        public ProductReportRowBuilder category(String category) { this.category = category; return this; }
        public ProductReportRowBuilder price(BigDecimal price) { this.price = price; return this; }
        public ProductReportRowBuilder stockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; return this; }
        public ProductReportRowBuilder unitsSold(Long unitsSold) { this.unitsSold = unitsSold; return this; }
        public ProductReportRowBuilder status(String status) { this.status = status; return this; }
        public ProductReportRowBuilder rating(Double rating) { this.rating = rating; return this; }

        public ProductReportRow build() {
            return new ProductReportRow(productId, productName, merchantName, category, price, stockQuantity, unitsSold, status, rating);
        }
    }
}
