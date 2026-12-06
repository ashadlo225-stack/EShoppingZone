package com.eshoppingzone.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundResponse {
    private Long refundId;
    private Long orderId;
    private Long customerId;
    private BigDecimal amount;
    private String reason;
    private String comments;
    private String status;
    private String adminNotes;
    private LocalDateTime requestedAt;
    private LocalDateTime processedAt;
}
