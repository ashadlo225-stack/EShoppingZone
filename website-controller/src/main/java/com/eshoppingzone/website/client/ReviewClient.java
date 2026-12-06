package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "review-client", url = "${services.review-service.url:http://localhost:8087}")
public interface ReviewClient {

    @PostMapping("/api/reviews")
    ApiResponse<ReviewDto> createReview(@RequestBody CreateReviewRequest request);

    @GetMapping("/api/reviews/product/{id}")
    ApiResponse<List<ReviewDto>> getReviewsByProduct(@PathVariable("id") Long id);

    @GetMapping("/api/reviews/product/{id}/summary")
    ApiResponse<ProductRatingSummaryDto> getRatingSummary(@PathVariable("id") Long id);

    @DeleteMapping("/api/reviews/{reviewId}")
    ApiResponse<Void> deleteReview(@PathVariable("reviewId") Long reviewId);

    @PostMapping("/api/reviews/reports")
    ApiResponse<ReportDto> createReport(@RequestBody CreateReportRequest request);

    @GetMapping("/api/reviews/reports/admin")
    ApiResponse<List<ReportDto>> getAllReports();

    @PutMapping("/api/reviews/reports/{reportId}/resolve")
    ApiResponse<ReportDto> resolveReport(
            @PathVariable("reportId") Long reportId,
            @RequestParam("status") String status,
            @RequestParam(value = "adminNotes", required = false) String adminNotes);
}
