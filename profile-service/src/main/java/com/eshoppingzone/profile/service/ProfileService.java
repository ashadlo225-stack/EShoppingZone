package com.eshoppingzone.profile.service;

import com.eshoppingzone.profile.dto.ChangePasswordRequest;
import com.eshoppingzone.profile.dto.UserProfileRequest;
import com.eshoppingzone.profile.dto.UserProfileResponse;
import com.eshoppingzone.profile.entity.Role;

import java.util.List;

public interface ProfileService {
    UserProfileResponse addNewCustomerProfile(UserProfileRequest request);
    UserProfileResponse addNewMerchantProfile(UserProfileRequest request);
    UserProfileResponse addNewDeliveryProfile(UserProfileRequest request);
    UserProfileResponse createProfile(UserProfileRequest request, Role role);

    List<UserProfileResponse> getAllProfiles();
    UserProfileResponse getByProfileId(Long id);
    UserProfileResponse getByEmail(String email);
    UserProfileResponse findByMobileNo(Long mobileNumber);
    List<UserProfileResponse> getProfilesByRole(Role role);

    UserProfileResponse updateProfile(Long id, UserProfileRequest request);
    UserProfileResponse updateRole(Long id, Role role);
    void changePassword(Long id, ChangePasswordRequest request);
    void deleteProfile(Long id);
}
