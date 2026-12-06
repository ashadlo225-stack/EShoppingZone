package com.eshoppingzone.support.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RespondTicketRequest {

    @NotBlank(message = "status is required")
    private String status;

    @NotBlank(message = "adminResponse is required")
    private String adminResponse;
}
