package com.eshoppingzone.order.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {
    private Long profileId;
    private String fullName;
    private String email;
    private Long mobileNumber;
    private String role;
    private List<AddressDto> addresses;
}
