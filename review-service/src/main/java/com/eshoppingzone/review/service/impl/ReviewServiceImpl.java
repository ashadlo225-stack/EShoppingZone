package com.eshoppingzone.review.service.impl;

import com.eshoppingzone.review.dto.*;
import com.eshoppingzone.review.entity.ProductReport;
import com.eshoppingzone.review.entity.ProductReview;
import com.eshoppingzone.review.exception.ResourceNotFoundException;
import com.eshoppingzone.review.repository.ProductReportRepository;
import com.eshoppingzone.review.client.ProductServiceClient;
import com.eshoppingzone.review.dto.ApiResponse;
import com.eshoppingzone.review.dto.ProductRatingDto;
import com.eshoppingzone.review.repository.ProductReviewRepository;
import com.eshoppingzone.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewServiceImpl.class);

    private final ProductReviewRepository reviewRepository;
    private final ProductReportRepository reportRepository;
    private final ProductServiceClient productServiceClient;

    @Override
    @Transactional
    public ReviewDto createReview(CreateReviewRequest request) {
        ProductReview review = ProductReview.builder()
                .productId(request.getProductId())
                .profileId(request.getProfileId())
                .customerName(request.getCustomerName())
                .rating(request.getRating())
                .title(request.getTitle())
                .comment(request.getComment())
                .isVerifiedPurchase(request.getIsVerifiedPurchase() != null ? request.getIsVerifiedPurchase() : true)
                .isReported(false)
                .build();

        ProductReview saved = reviewRepository.save(review);
        log.info("Saved review ID: {} for Product ID: {}", saved.getReviewId(), saved.getProductId());

        // Recalculate average rating for the product
        updateProductAverageRating(request.getProductId());

        return mapToReviewDto(saved);
    }

    /** Seed rating shown by the catalogue for products that have no reviews yet. */
    private double fetchCatalogueRating(Long productId) {
        try {
            ApiResponse<ProductRatingDto> resp = productServiceClient.getProduct(productId);
            if (resp != null && resp.getData() != null && resp.getData().getRating() != null) {
                return resp.getData().getRating();
            }
        } catch (Exception e) {
            log.warn("Could not read catalogue rating for product {}: {}", productId, e.getMessage());
        }
        return 0.0;
    }

    private void updateProductAverageRating(Long productId) {
        List<ProductReview> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        if (!reviews.isEmpty()) {
            double avg = reviews.stream()
                    .mapToInt(ProductReview::getRating)
                    .average()
                    .orElse(0.0);
            double roundedAvg = BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP).doubleValue();

            try {
                productServiceClient.updateRating(productId, roundedAvg);
                log.info("Updated product {} average rating to {}", productId, roundedAvg);
            } catch (Exception e) {
                // The review itself is saved; the catalogue rating is refreshed on the next review change.
                log.warn("Could not push average rating for product {} to product-service: {}", productId, e.getMessage());
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewDto> getReviewsByProductId(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .map(this::mapToReviewDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewDto> getReviewsByProductIdPaged(Long productId, Pageable pageable) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId, pageable)
                .map(this::mapToReviewDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductRatingSummaryDto getRatingSummary(Long productId) {
        List<ProductReview> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        long total = reviews.size();

        Map<Integer, Long> counts = new HashMap<>();
        Map<Integer, Integer> percentages = new HashMap<>();

        for (int i = 1; i <= 5; i++) {
            counts.put(i, 0L);
            percentages.put(i, 0);
        }

        if (total == 0) {
            double baseRating = fetchCatalogueRating(productId);
            return ProductRatingSummaryDto.builder()
                    .productId(productId)
                    .averageRating(baseRating)
                    .totalReviews(0L)
                    .ratingCounts(counts)
                    .ratingPercentages(percentages)
                    .build();
        }

        double sum = 0;
        for (ProductReview r : reviews) {
            int score = (r.getRating() != null && r.getRating() >= 1 && r.getRating() <= 5) ? r.getRating() : 5;
            counts.put(score, counts.get(score) + 1);
            sum += score;
        }

        for (int i = 1; i <= 5; i++) {
            int pct = (int) Math.round(((double) counts.get(i) / total) * 100);
            percentages.put(i, pct);
        }

        double avg = BigDecimal.valueOf(sum / total).setScale(1, RoundingMode.HALF_UP).doubleValue();

        return ProductRatingSummaryDto.builder()
                .productId(productId)
                .averageRating(avg)
                .totalReviews(total)
                .ratingCounts(counts)
                .ratingPercentages(percentages)
                .build();
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId) {
        ProductReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));
        Long productId = review.getProductId();
        reviewRepository.delete(review);
        updateProductAverageRating(productId);
    }

    @Override
    @Transactional
    public ReportDto createReport(CreateReportRequest request) {
        ProductReport report = ProductReport.builder()
                .reportType(request.getReportType())
                .targetId(request.getTargetId())
                .targetTitle(request.getTargetTitle())
                .reporterProfileId(request.getReporterProfileId())
                .reporterName(request.getReporterName())
                .reason(request.getReason())
                .details(request.getDetails())
                .status("PENDING")
                .build();

        ProductReport saved = reportRepository.save(report);

        // If reporting a review, flag it
        if ("REVIEW".equalsIgnoreCase(request.getReportType())) {
            reviewRepository.findById(request.getTargetId()).ifPresent(r -> {
                r.setIsReported(true);
                reviewRepository.save(r);
            });
        }

        log.info("Created report ID: {} for type: {}", saved.getReportId(), saved.getReportType());
        return mapToReportDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportDto> getAllReports() {
        return reportRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::mapToReportDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportDto> getAllReportsPaged(Pageable pageable) {
        return reportRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::mapToReportDto);
    }

    @Override
    @Transactional
    public ReportDto resolveReport(Long reportId, String status, String adminNotes) {
        ProductReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + reportId));

        report.setStatus(status != null ? status : "RESOLVED");
        report.setAdminNotes(adminNotes);
        report.setResolvedAt(LocalDateTime.now());

        ProductReport updated = reportRepository.save(report);
        return mapToReportDto(updated);
    }

    private ReviewDto mapToReviewDto(ProductReview review) {
        return ReviewDto.builder()
                .reviewId(review.getReviewId())
                .productId(review.getProductId())
                .profileId(review.getProfileId())
                .customerName(review.getCustomerName())
                .rating(review.getRating())
                .title(review.getTitle())
                .comment(review.getComment())
                .isVerifiedPurchase(review.getIsVerifiedPurchase())
                .isReported(review.getIsReported())
                .createdAt(review.getCreatedAt())
                .build();
    }

    private ReportDto mapToReportDto(ProductReport report) {
        return ReportDto.builder()
                .reportId(report.getReportId())
                .reportType(report.getReportType())
                .targetId(report.getTargetId())
                .targetTitle(report.getTargetTitle())
                .reporterProfileId(report.getReporterProfileId())
                .reporterName(report.getReporterName())
                .reason(report.getReason())
                .details(report.getDetails())
                .status(report.getStatus())
                .adminNotes(report.getAdminNotes())
                .createdAt(report.getCreatedAt())
                .resolvedAt(report.getResolvedAt())
                .build();
    }
}
