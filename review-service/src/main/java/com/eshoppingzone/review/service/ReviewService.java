package com.eshoppingzone.review.service;

import com.eshoppingzone.review.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ReviewService {
    ReviewDto createReview(CreateReviewRequest request);
    List<ReviewDto> getReviewsByProductId(Long productId);
    Page<ReviewDto> getReviewsByProductIdPaged(Long productId, Pageable pageable);
    ProductRatingSummaryDto getRatingSummary(Long productId);
    void deleteReview(Long reviewId);

    ReportDto createReport(CreateReportRequest request);
    List<ReportDto> getAllReports();
    Page<ReportDto> getAllReportsPaged(Pageable pageable);
    ReportDto resolveReport(Long reportId, String status, String adminNotes);
}
