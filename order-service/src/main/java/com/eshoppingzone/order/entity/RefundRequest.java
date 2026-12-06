package com.eshoppingzone.order.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "refund_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long refundId;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String reason; // DAMAGED, WRONG_ITEM, DEFECTIVE, NOT_AS_DESCRIBED, CANCELLED_BEFORE_SHIP, OTHER

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Builder.Default
    @Column(nullable = false)
    private String status = "REQUESTED"; // REQUESTED, APPROVED, REJECTED, REFUNDED

    private String adminNotes;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime requestedAt;

    private LocalDateTime processedAt;
}
