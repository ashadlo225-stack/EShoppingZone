package com.eshoppingzone.review.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "product_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;

    @Column(nullable = false)
    private String reportType; // PRODUCT, REVIEW

    @Column(nullable = false)
    private Long targetId; // productId or reviewId

    private String targetTitle;

    @Column(nullable = false)
    private Long reporterProfileId;

    @Column(nullable = false)
    private String reporterName;

    @Column(nullable = false)
    private String reason; // INAPPROPRIATE, COUNTERFEIT, MISLEADING, SPAM, OFFENSIVE, OTHER

    @Column(columnDefinition = "TEXT")
    private String details;

    @Builder.Default
    private String status = "PENDING"; // PENDING, INVESTIGATING, RESOLVED, DISMISSED

    private String adminNotes;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;
}
