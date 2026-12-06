package com.eshoppingzone.profile.mapper;

import com.eshoppingzone.profile.dto.UserProfileRequest;
import com.eshoppingzone.profile.dto.UserProfileResponse;
import com.eshoppingzone.profile.entity.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProfileMapper {

    private final AddressMapper addressMapper;

    public UserProfile toEntity(UserProfileRequest request) {
        if (request == null) return null;
        UserProfile profile = UserProfile.builder()
                .fullName(request.getFullName())
                .image(request.getImage())
                .email(request.getEmail())
                .mobileNumber(request.getMobileNumber())
                .about(request.getAbout())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .role(request.getRole())
                .availabilityStatus(request.getAvailabilityStatus())
                .vehicleType(request.getVehicleType())
                .vehicleNumber(request.getVehicleNumber())
                .licenseNumber(request.getLicenseNumber())
                .deliveryZone(request.getDeliveryZone())
                .password(request.getPassword())
                .build();

        if (request.getAddresses() != null) {
            request.getAddresses().forEach(addrReq -> profile.addAddress(addressMapper.toEntity(addrReq)));
        }
        return profile;
    }

    public UserProfileResponse toResponse(UserProfile profile) {
        if (profile == null) return null;
        return UserProfileResponse.builder()
                .profileId(profile.getProfileId())
                .fullName(profile.getFullName())
                .image(profile.getImage())
                .email(profile.getEmail())
                .mobileNumber(profile.getMobileNumber())
                .about(profile.getAbout())
                .dateOfBirth(profile.getDateOfBirth())
                .gender(profile.getGender())
                .role(profile.getRole())
                .accountStatus(profile.getAccountStatus())
                .approvalStatus(profile.getApprovalStatus())
                .availabilityStatus(profile.getAvailabilityStatus())
                .vehicleType(profile.getVehicleType())
                .vehicleNumber(profile.getVehicleNumber())
                .licenseNumber(profile.getLicenseNumber())
                .deliveryZone(profile.getDeliveryZone())
                .addresses(profile.getAddresses() != null
                        ? profile.getAddresses().stream().map(addressMapper::toResponse).collect(Collectors.toList())
                        : null)
                .build();
    }
}
