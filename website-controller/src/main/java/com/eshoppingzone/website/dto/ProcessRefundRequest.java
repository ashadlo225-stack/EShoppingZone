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
public class ProcessRefundRequest {
    private String action; // APPROVED, REJECTED
    private String adminNotes;

    public ProcessRefundRequest() {}

    public ProcessRefundRequest(String action, String adminNotes) {
        this.action = action;
        this.adminNotes = adminNotes;
    }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }

    public static ProcessRefundRequestBuilder builder() {
        return new ProcessRefundRequestBuilder();
    }

    public static class ProcessRefundRequestBuilder {
        private String action;
        private String adminNotes;

        public ProcessRefundRequestBuilder action(String action) { this.action = action; return this; }
        public ProcessRefundRequestBuilder adminNotes(String adminNotes) { this.adminNotes = adminNotes; return this; }

        public ProcessRefundRequest build() {
            return new ProcessRefundRequest(action, adminNotes);
        }
    }
}
