package com.eshoppingzone.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRatingSummaryDto {
    private Long productId;
    private Double averageRating;
    private Long totalReviews;
    private Map<Integer, Long> ratingCounts; // 5 -> 12, 4 -> 3, etc.
    private Map<Integer, Integer> ratingPercentages; // 5 -> 80%, 4 -> 20%, etc.
}
