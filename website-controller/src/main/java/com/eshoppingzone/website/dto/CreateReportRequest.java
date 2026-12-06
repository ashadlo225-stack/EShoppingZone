package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@Builder
public class CreateReportRequest {
    private String reportType;
    private Long targetId;
    private String targetTitle;
    private Long reporterProfileId;
    private String reporterName;
    private String reason;
    private String details;

    public CreateReportRequest() {}

    public CreateReportRequest(String reportType, Long targetId, String targetTitle, Long reporterProfileId, String reporterName, String reason, String details) {
        this.reportType = reportType;
        this.targetId = targetId;
        this.targetTitle = targetTitle;
        this.reporterProfileId = reporterProfileId;
        this.reporterName = reporterName;
        this.reason = reason;
        this.details = details;
    }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }

    public String getTargetTitle() { return targetTitle; }
    public void setTargetTitle(String targetTitle) { this.targetTitle = targetTitle; }

    public Long getReporterProfileId() { return reporterProfileId; }
    public void setReporterProfileId(Long reporterProfileId) { this.reporterProfileId = reporterProfileId; }

    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public static CreateReportRequestBuilder builder() {
        return new CreateReportRequestBuilder();
    }

    public static class CreateReportRequestBuilder {
        private String reportType;
        private Long targetId;
        private String targetTitle;
        private Long reporterProfileId;
        private String reporterName;
        private String reason;
        private String details;

        public CreateReportRequestBuilder reportType(String reportType) { this.reportType = reportType; return this; }
        public CreateReportRequestBuilder targetId(Long targetId) { this.targetId = targetId; return this; }
        public CreateReportRequestBuilder targetTitle(String targetTitle) { this.targetTitle = targetTitle; return this; }
        public CreateReportRequestBuilder reporterProfileId(Long reporterProfileId) { this.reporterProfileId = reporterProfileId; return this; }
        public CreateReportRequestBuilder reporterName(String reporterName) { this.reporterName = reporterName; return this; }
        public CreateReportRequestBuilder reason(String reason) { this.reason = reason; return this; }
        public CreateReportRequestBuilder details(String details) { this.details = details; return this; }

        public CreateReportRequest build() {
            return new CreateReportRequest(reportType, targetId, targetTitle, reporterProfileId, reporterName, reason, details);
        }
    }
}
