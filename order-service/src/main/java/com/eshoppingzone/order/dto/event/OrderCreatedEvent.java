package com.eshoppingzone.order.dto.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent implements Serializable {
    private String eventType;
    private Long orderId;
    private Long customerId;
    private BigDecimal amount;
    private String paymentMode;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
