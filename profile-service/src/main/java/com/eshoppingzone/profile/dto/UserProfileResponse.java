package com.eshoppingzone.profile.dto;

import com.eshoppingzone.profile.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Long profileId;
    private String fullName;
    private String image;
    private String email;
    private Long mobileNumber;
    private String about;
    private LocalDate dateOfBirth;
    private String gender;
    private Role role;
    private com.eshoppingzone.profile.entity.AccountStatus accountStatus;
    private com.eshoppingzone.profile.entity.ApprovalStatus approvalStatus;
    private com.eshoppingzone.profile.entity.AvailabilityStatus availabilityStatus;
    private String vehicleType;
    private String vehicleNumber;
    private String licenseNumber;
    private String deliveryZone;
    private List<AddressResponse> addresses;
}
