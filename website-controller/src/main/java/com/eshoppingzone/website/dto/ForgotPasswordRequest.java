package com.eshoppingzone.website.dto;

import lombok.*;

@Data
@Getter
@Setter
@Builder
public class ForgotPasswordRequest {
    private String email;

    public ForgotPasswordRequest() {}

    public ForgotPasswordRequest(String email) {
        this.email = email;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public static ForgotPasswordRequestBuilder builder() {
        return new ForgotPasswordRequestBuilder();
    }

    public static class ForgotPasswordRequestBuilder {
        private String email;

        public ForgotPasswordRequestBuilder email(String email) { this.email = email; return this; }

        public ForgotPasswordRequest build() {
            return new ForgotPasswordRequest(email);
        }
    }
}
