package com.eshoppingzone.profile.controller;

import com.eshoppingzone.profile.dto.ApiResponse;
import com.eshoppingzone.profile.dto.UserProfileRequest;
import com.eshoppingzone.profile.dto.UserProfileResponse;
import com.eshoppingzone.profile.entity.Role;
import com.eshoppingzone.profile.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "Endpoints for managing user profiles and roles")
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/customer")
    @Operation(summary = "Create a customer profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> addCustomer(@Valid @RequestBody UserProfileRequest request) {
        UserProfileResponse response = profileService.addNewCustomerProfile(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Customer profile created", response));
    }

    @PostMapping("/merchant")
    @Operation(summary = "Create a merchant profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> addMerchant(@Valid @RequestBody UserProfileRequest request) {
        UserProfileResponse response = profileService.addNewMerchantProfile(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Merchant profile created", response));
    }

    @PostMapping("/delivery")
    @Operation(summary = "Create a delivery agent profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> addDelivery(@Valid @RequestBody UserProfileRequest request) {
        UserProfileResponse response = profileService.addNewDeliveryProfile(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Delivery agent profile created", response));
    }

    @GetMapping
    @Operation(summary = "Get all user profiles")
    public ResponseEntity<ApiResponse<List<UserProfileResponse>>> getAllProfiles() {
        List<UserProfileResponse> profiles = profileService.getAllProfiles();
        return ResponseEntity.ok(ApiResponse.ok("Profiles retrieved", profiles));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user profile by profile ID")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfileById(@PathVariable Long id) {
        UserProfileResponse response = profileService.getByProfileId(id);
        return ResponseEntity.ok(ApiResponse.ok("Profile retrieved", response));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get user profile by email")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfileByEmail(@PathVariable String email) {
        UserProfileResponse response = profileService.getByEmail(email);
        return ResponseEntity.ok(ApiResponse.ok("Profile retrieved", response));
    }

    @GetMapping("/mobile/{mobile}")
    @Operation(summary = "Get user profile by mobile number")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfileByMobile(@PathVariable Long mobile) {
        UserProfileResponse response = profileService.findByMobileNo(mobile);
        return ResponseEntity.ok(ApiResponse.ok("Profile retrieved", response));
    }

    @GetMapping("/role/{role}")
    @Operation(summary = "Get profiles by role")
    public ResponseEntity<ApiResponse<List<UserProfileResponse>>> getProfilesByRole(@PathVariable Role role) {
        List<UserProfileResponse> profiles = profileService.getProfilesByRole(role);
        return ResponseEntity.ok(ApiResponse.ok("Profiles retrieved", profiles));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody UserProfileRequest request) {
        UserProfileResponse response = profileService.updateProfile(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Profile updated", response));
    }

    @PatchMapping("/{id}/role")
    @Operation(summary = "Update user role")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateRole(
            @PathVariable Long id,
            @RequestParam Role role) {
        UserProfileResponse response = profileService.updateRole(id, role);
        return ResponseEntity.ok(ApiResponse.ok("Profile role updated", response));
    }

    @PostMapping("/{id}/change-password")
    @Operation(summary = "Change user password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody com.eshoppingzone.profile.dto.ChangePasswordRequest request) {
        profileService.changePassword(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Password changed successfully", null));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user profile")
    public ResponseEntity<ApiResponse<Void>> deleteProfile(@PathVariable Long id) {
        profileService.deleteProfile(id);
        return ResponseEntity.ok(ApiResponse.ok("Profile deleted", null));
    }
}
