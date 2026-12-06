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
public class ProductPerformanceDto {
    private Long productId;
    private String productName;
    private String category;
    private BigDecimal price;
    private Integer stockQuantity;
    private String image;
    @Builder.Default
    private int unitsSold = 0;
    @Builder.Default
    private BigDecimal totalRevenue = BigDecimal.ZERO;
    @Builder.Default
    private double averageRating = 0.0;
    @Builder.Default
    private long reviewCount = 0;

    public ProductPerformanceDto() {}

    public ProductPerformanceDto(Long productId, String productName, String category, BigDecimal price, Integer stockQuantity, String image, int unitsSold, BigDecimal totalRevenue, double averageRating, long reviewCount) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.image = image;
        this.unitsSold = unitsSold;
        this.totalRevenue = totalRevenue != null ? totalRevenue : BigDecimal.ZERO;
        this.averageRating = averageRating;
        this.reviewCount = reviewCount;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public int getUnitsSold() { return unitsSold; }
    public void setUnitsSold(int unitsSold) { this.unitsSold = unitsSold; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public long getReviewCount() { return reviewCount; }
    public void setReviewCount(long reviewCount) { this.reviewCount = reviewCount; }

    public static ProductPerformanceDtoBuilder builder() {
        return new ProductPerformanceDtoBuilder();
    }

    public static class ProductPerformanceDtoBuilder {
        private Long productId;
        private String productName;
        private String category;
        private BigDecimal price;
        private Integer stockQuantity;
        private String image;
        private int unitsSold = 0;
        private BigDecimal totalRevenue = BigDecimal.ZERO;
        private double averageRating = 0.0;
        private long reviewCount = 0;

        public ProductPerformanceDtoBuilder productId(Long productId) { this.productId = productId; return this; }
        public ProductPerformanceDtoBuilder productName(String productName) { this.productName = productName; return this; }
        public ProductPerformanceDtoBuilder category(String category) { this.category = category; return this; }
        public ProductPerformanceDtoBuilder price(BigDecimal price) { this.price = price; return this; }
        public ProductPerformanceDtoBuilder stockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; return this; }
        public ProductPerformanceDtoBuilder image(String image) { this.image = image; return this; }
        public ProductPerformanceDtoBuilder unitsSold(int unitsSold) { this.unitsSold = unitsSold; return this; }
        public ProductPerformanceDtoBuilder totalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; return this; }
        public ProductPerformanceDtoBuilder averageRating(double averageRating) { this.averageRating = averageRating; return this; }
        public ProductPerformanceDtoBuilder reviewCount(long reviewCount) { this.reviewCount = reviewCount; return this; }

        public ProductPerformanceDto build() {
            return new ProductPerformanceDto(productId, productName, category, price, stockQuantity, image, unitsSold, totalRevenue, averageRating, reviewCount);
        }
    }
}
