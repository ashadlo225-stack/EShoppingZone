package com.eshoppingzone.review.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateReportRequest {

    @NotBlank(message = "Report type is required (PRODUCT or REVIEW)")
    private String reportType;

    @NotNull(message = "Target ID is required")
    private Long targetId;

    private String targetTitle;

    @NotNull(message = "Reporter Profile ID is required")
    private Long reporterProfileId;

    @NotBlank(message = "Reporter Name is required")
    private String reporterName;

    @NotBlank(message = "Reason is required")
    private String reason;

    private String details;
}
