package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Data
@Getter
@Setter
@Builder
public class UserSession implements Serializable {
    private Long profileId;
    private String fullName;
    private String email;
    private String role; // CUSTOMER, MERCHANT, DELIVERY_AGENT
    private String token; // JWT
    private String image;

    public UserSession(Long profileId, String fullName, String email, String role, String token, String image) {
        this.profileId = profileId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.token = token;
        this.image = image;
    }

    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public boolean isLoggedIn() {
        return profileId != null && token != null;
    }

    public boolean isCustomer() {
        return "CUSTOMER".equalsIgnoreCase(role);
    }

    public boolean isMerchant() {
        return "MERCHANT".equalsIgnoreCase(role);
    }

    public boolean isDeliveryAgent() {
        return "DELIVERY_AGENT".equalsIgnoreCase(role);
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public static UserSessionBuilder builder() {
        return new UserSessionBuilder();
    }

    public static class UserSessionBuilder {
        private Long profileId;
        private String fullName;
        private String email;
        private String role;
        private String token;
        private String image;

        public UserSessionBuilder profileId(Long profileId) { this.profileId = profileId; return this; }
        public UserSessionBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public UserSessionBuilder email(String email) { this.email = email; return this; }
        public UserSessionBuilder role(String role) { this.role = role; return this; }
        public UserSessionBuilder token(String token) { this.token = token; return this; }
        public UserSessionBuilder image(String image) { this.image = image; return this; }

        public UserSession build() {
            return new UserSession(profileId, fullName, email, role, token, image);
        }
    }
}
