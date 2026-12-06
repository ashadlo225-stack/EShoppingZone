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
public class CreateReviewRequest {
    private Long productId;
    private Long profileId;
    private String customerName;
    private Integer rating;
    private String title;
    private String comment;
    private Boolean isVerifiedPurchase;

    public CreateReviewRequest() {}

    public CreateReviewRequest(Long productId, Long profileId, String customerName, Integer rating, String title, String comment, Boolean isVerifiedPurchase) {
        this.productId = productId;
        this.profileId = profileId;
        this.customerName = customerName;
        this.rating = rating;
        this.title = title;
        this.comment = comment;
        this.isVerifiedPurchase = isVerifiedPurchase;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Boolean getIsVerifiedPurchase() { return isVerifiedPurchase; }
    public void setIsVerifiedPurchase(Boolean isVerifiedPurchase) { this.isVerifiedPurchase = isVerifiedPurchase; }

    public static CreateReviewRequestBuilder builder() {
        return new CreateReviewRequestBuilder();
    }

    public static class CreateReviewRequestBuilder {
        private Long productId;
        private Long profileId;
        private String customerName;
        private Integer rating;
        private String title;
        private String comment;
        private Boolean isVerifiedPurchase;

        public CreateReviewRequestBuilder productId(Long productId) { this.productId = productId; return this; }
        public CreateReviewRequestBuilder profileId(Long profileId) { this.profileId = profileId; return this; }
        public CreateReviewRequestBuilder customerName(String customerName) { this.customerName = customerName; return this; }
        public CreateReviewRequestBuilder rating(Integer rating) { this.rating = rating; return this; }
        public CreateReviewRequestBuilder title(String title) { this.title = title; return this; }
        public CreateReviewRequestBuilder comment(String comment) { this.comment = comment; return this; }
        public CreateReviewRequestBuilder isVerifiedPurchase(Boolean isVerifiedPurchase) { this.isVerifiedPurchase = isVerifiedPurchase; return this; }

        public CreateReviewRequest build() {
            return new CreateReviewRequest(productId, profileId, customerName, rating, title, comment, isVerifiedPurchase);
        }
    }
}
