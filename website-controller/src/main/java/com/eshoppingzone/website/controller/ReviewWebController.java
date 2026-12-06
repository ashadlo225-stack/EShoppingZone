package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.ReviewClient;
import com.eshoppingzone.website.dto.*;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ReviewWebController {

    private static final Logger log = LoggerFactory.getLogger(ReviewWebController.class);

    private final ReviewClient reviewClient;
    private final WebSessionService sessionService;

    @PostMapping("/products/{productId}/reviews")
    public String submitReview(
            @PathVariable Long productId,
            @RequestParam Integer rating,
            @RequestParam String title,
            @RequestParam String comment,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please sign in to write a review.");
            return "redirect:/login?redirect=/products/" + productId;
        }

        UserSession user = sessionService.getCurrentUser();

        try {
            CreateReviewRequest request = CreateReviewRequest.builder()
                    .productId(productId)
                    .profileId(user.getProfileId())
                    .customerName(user.getFullName() != null ? user.getFullName() : "Verified Customer")
                    .rating(rating)
                    .title(title)
                    .comment(comment)
                    .isVerifiedPurchase(true)
                    .build();

            ApiResponse<ReviewDto> resp = reviewClient.createReview(request);
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Thank you! Your " + rating + "★ review has been submitted.");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Unable to submit review.");
            }
        } catch (Exception e) {
            log.error("Review submission error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to submit review: " + e.getMessage());
        }

        return "redirect:/products/" + productId;
    }

    @PostMapping("/products/report")
    public String submitReport(
            @RequestParam String reportType,
            @RequestParam Long targetId,
            @RequestParam(required = false) String targetTitle,
            @RequestParam String reason,
            @RequestParam(required = false) String details,
            @RequestParam(required = false) Long redirectProductId,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please sign in to report content.");
            return "redirect:/login";
        }

        UserSession user = sessionService.getCurrentUser();

        try {
            CreateReportRequest request = CreateReportRequest.builder()
                    .reportType(reportType)
                    .targetId(targetId)
                    .targetTitle(targetTitle != null ? targetTitle : (reportType + " #" + targetId))
                    .reporterProfileId(user.getProfileId())
                    .reporterName(user.getFullName())
                    .reason(reason)
                    .details(details)
                    .build();

            ApiResponse<ReportDto> resp = reviewClient.createReport(request);
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Report submitted. Our moderation team will investigate this " + reportType.toLowerCase() + ".");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Could not submit report.");
            }
        } catch (Exception e) {
            log.error("Content report submission error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to report content: " + e.getMessage());
        }

        if (redirectProductId != null) {
            return "redirect:/products/" + redirectProductId;
        }
        return "redirect:/products";
    }

    // Admin Content Moderation Center
    @GetMapping({"/admin/moderation", "/admin/reported-content"})
    public String adminReports(Model model, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn() || !sessionService.getCurrentUser().isAdmin()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Administrator privileges required to access content reports.");
            return "redirect:/login";
        }

        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        try {
            ApiResponse<List<ReportDto>> resp = reviewClient.getAllReports();
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                model.addAttribute("reports", resp.getData());
            } else {
                model.addAttribute("reports", new ArrayList<>());
            }
        } catch (Exception e) {
            log.error("Error loading reports in admin: {}", e.getMessage());
            model.addAttribute("reports", new ArrayList<>());
        }

        return "admin/moderation";
    }

    @PostMapping("/admin/reports/{reportId}/resolve")
    public String resolveReport(
            @PathVariable Long reportId,
            @RequestParam String status,
            @RequestParam(required = false) String adminNotes,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn() || !sessionService.getCurrentUser().isAdmin()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Administrator privileges required.");
            return "redirect:/login";
        }

        try {
            ApiResponse<ReportDto> resp = reviewClient.resolveReport(reportId, status, adminNotes);
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Report #" + reportId + " marked as " + status + ".");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to update report.");
            }
        } catch (Exception e) {
            log.error("Report resolve error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to resolve report: " + e.getMessage());
        }

        return "redirect:/admin/moderation";
    }
}
