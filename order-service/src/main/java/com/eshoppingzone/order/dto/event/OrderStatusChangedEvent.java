package com.eshoppingzone.order.dto.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusChangedEvent implements Serializable {
    private String eventType;
    private Long orderId;
    private Long customerId;
    private String previousStatus;
    private String newStatus;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
