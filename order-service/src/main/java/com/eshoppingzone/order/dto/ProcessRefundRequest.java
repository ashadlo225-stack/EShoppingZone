package com.eshoppingzone.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessRefundRequest {

    @NotBlank(message = "Action is required (APPROVED or REJECTED)")
    private String action; // APPROVED, REJECTED

    private String adminNotes;
}
