package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Data
@Getter
@Setter
@Builder
public class ProductRatingSummaryDto {
    private Long productId;
    private Double averageRating;
    private Long totalReviews;
    private Map<Integer, Long> ratingCounts;
    private Map<Integer, Integer> ratingPercentages;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Double getAverageRating() { return averageRating; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }

    public Long getTotalReviews() { return totalReviews; }
    public void setTotalReviews(Long totalReviews) { this.totalReviews = totalReviews; }

    public Map<Integer, Long> getRatingCounts() { return ratingCounts != null ? ratingCounts : new HashMap<>(); }
    public void setRatingCounts(Map<Integer, Long> ratingCounts) { this.ratingCounts = ratingCounts; }

    public Map<Integer, Integer> getRatingPercentages() { return ratingPercentages != null ? ratingPercentages : new HashMap<>(); }
    public void setRatingPercentages(Map<Integer, Integer> ratingPercentages) { this.ratingPercentages = ratingPercentages; }

    public static ProductRatingSummaryDtoBuilder builder() {
        return new ProductRatingSummaryDtoBuilder();
    }

    public static class ProductRatingSummaryDtoBuilder {
        private Long productId;
        private Double averageRating;
        private Long totalReviews;
        private Map<Integer, Long> ratingCounts = new HashMap<>();
        private Map<Integer, Integer> ratingPercentages = new HashMap<>();

        public ProductRatingSummaryDtoBuilder productId(Long productId) { this.productId = productId; return this; }
        public ProductRatingSummaryDtoBuilder averageRating(Double averageRating) { this.averageRating = averageRating; return this; }
        public ProductRatingSummaryDtoBuilder totalReviews(Long totalReviews) { this.totalReviews = totalReviews; return this; }
        public ProductRatingSummaryDtoBuilder ratingCounts(Map<Integer, Long> ratingCounts) { this.ratingCounts = ratingCounts; return this; }
        public ProductRatingSummaryDtoBuilder ratingPercentages(Map<Integer, Integer> ratingPercentages) { this.ratingPercentages = ratingPercentages; return this; }

        public ProductRatingSummaryDto build() {
            return new ProductRatingSummaryDto(productId, averageRating, totalReviews, ratingCounts, ratingPercentages);
        }
    }
}
