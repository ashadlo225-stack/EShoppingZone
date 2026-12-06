package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "profile-client", url = "${services.profile-service.url:http://localhost:8081}")
public interface ProfileClient {

    @PostMapping("/api/auth/login")
    ApiResponse<UserSession> login(@RequestBody LoginRequest request);

    @PostMapping("/api/auth/register")
    ApiResponse<UserProfileDto> register(@RequestBody RegistrationRequest request);

    @PostMapping("/api/auth/forgot-password")
    ApiResponse<String> forgotPassword(@RequestBody ForgotPasswordRequest request);

    @PostMapping("/api/auth/reset-password")
    ApiResponse<Void> resetPassword(@RequestBody ResetPasswordRequest request);

    @GetMapping("/api/profiles/{id}")
    ApiResponse<UserProfileDto> getProfileById(@PathVariable("id") Long id);

    @GetMapping("/api/profiles/email/{email}")
    ApiResponse<UserProfileDto> getProfileByEmail(@PathVariable("email") String email);

    @PutMapping("/api/profiles/{id}")
    ApiResponse<UserProfileDto> updateProfile(@PathVariable("id") Long id, @RequestBody UserProfileDto request);

    @PostMapping("/api/profiles/{id}/change-password")
    ApiResponse<Void> changePassword(@PathVariable("id") Long id, @RequestBody ChangePasswordRequest request);

    @GetMapping("/api/profiles/{profileId}/addresses")
    ApiResponse<List<AddressDto>> getAddresses(@PathVariable("profileId") Long profileId);

    @PostMapping("/api/profiles/{profileId}/addresses")
    ApiResponse<AddressDto> addAddress(@PathVariable("profileId") Long profileId, @RequestBody AddressDto request);

    @PutMapping("/api/profiles/{profileId}/addresses/{addressId}")
    ApiResponse<AddressDto> updateAddress(
            @PathVariable("profileId") Long profileId,
            @PathVariable("addressId") Long addressId,
            @RequestBody AddressDto request);

    @DeleteMapping("/api/profiles/{profileId}/addresses/{addressId}")
    ApiResponse<Void> deleteAddress(
            @PathVariable("profileId") Long profileId,
            @PathVariable("addressId") Long addressId);

    @GetMapping("/api/profiles")
    ApiResponse<List<UserProfileDto>> getAllProfiles();

    @PatchMapping("/api/profiles/{id}/role")
    ApiResponse<UserProfileDto> updateRole(@PathVariable("id") Long id, @RequestParam("role") String role);

    @DeleteMapping("/api/profiles/{id}")
    ApiResponse<Void> deleteProfile(@PathVariable("id") Long id);
}
