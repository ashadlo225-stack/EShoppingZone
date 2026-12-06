package com.eshoppingzone.review.controller;

import com.eshoppingzone.review.dto.*;
import com.eshoppingzone.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Product reviews, ratings and content reports")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @Operation(summary = "Submit a product review")
    public ResponseEntity<ApiResponse<ReviewDto>> createReview(@Valid @RequestBody CreateReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Review submitted successfully", reviewService.createReview(request)));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "List reviews of a product, newest first")
    public ResponseEntity<ApiResponse<List<ReviewDto>>> getReviewsByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok("Reviews retrieved successfully", reviewService.getReviewsByProductId(productId)));
    }

    @GetMapping("/product/{productId}/paged")
    @Operation(summary = "Paged reviews of a product")
    public ResponseEntity<ApiResponse<Page<ReviewDto>>> getReviewsByProductPaged(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Paged reviews retrieved",
                reviewService.getReviewsByProductIdPaged(productId, PageRequest.of(page, size))));
    }

    @GetMapping("/product/{productId}/summary")
    @Operation(summary = "Average rating and star distribution of a product")
    public ResponseEntity<ApiResponse<ProductRatingSummaryDto>> getRatingSummary(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok("Rating summary retrieved", reviewService.getRatingSummary(productId)));
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "Delete a review (moderation)")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok(ApiResponse.ok("Review deleted successfully", null));
    }

    @PostMapping("/reports")
    @Operation(summary = "Report a review or product")
    public ResponseEntity<ApiResponse<ReportDto>> createReport(@Valid @RequestBody CreateReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Report submitted successfully for review", reviewService.createReport(request)));
    }

    @GetMapping("/reports/admin")
    @Operation(summary = "All reports for the moderation desk")
    public ResponseEntity<ApiResponse<List<ReportDto>>> getAllReports() {
        return ResponseEntity.ok(ApiResponse.ok("All reports retrieved", reviewService.getAllReports()));
    }

    @GetMapping("/reports/admin/paged")
    @Operation(summary = "Paged reports for the moderation desk")
    public ResponseEntity<ApiResponse<Page<ReportDto>>> getAllReportsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Paged reports retrieved",
                reviewService.getAllReportsPaged(PageRequest.of(page, size))));
    }

    @PutMapping("/reports/{reportId}/resolve")
    @Operation(summary = "Resolve or dismiss a report")
    public ResponseEntity<ApiResponse<ReportDto>> resolveReport(
            @PathVariable Long reportId,
            @RequestParam(defaultValue = "RESOLVED") String status,
            @RequestParam(required = false) String adminNotes) {
        return ResponseEntity.ok(ApiResponse.ok("Report status updated", reviewService.resolveReport(reportId, status, adminNotes)));
    }
}
