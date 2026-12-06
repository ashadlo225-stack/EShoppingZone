package com.eshoppingzone.review.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "product_reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reviewId;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false)
    private Long profileId;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private Integer rating; // 1 to 5

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String comment;

    @Builder.Default
    private Boolean isVerifiedPurchase = true;

    @Builder.Default
    private Boolean isReported = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
