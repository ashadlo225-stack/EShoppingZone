package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.ProfileClient;
import com.eshoppingzone.website.dto.*;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileWebController {

    private static final Logger log = LoggerFactory.getLogger(ProfileWebController.class);

    private final ProfileClient profileClient;
    private final com.eshoppingzone.website.service.CouponService couponService;
    private final WebSessionService sessionService;

    @GetMapping
    public String viewProfile(Model model, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please log in to view your profile.");
            return "redirect:/login?redirect=/profile";
        }

        Long profileId = sessionService.getCurrentProfileId();
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        try {
            ApiResponse<UserProfileDto> response = profileClient.getProfileById(profileId);
            if (response != null && response.isSuccess() && response.getData() != null) {
                model.addAttribute("profile", response.getData());
                model.addAttribute("newAddress", new AddressDto());
                model.addAttribute("changePasswordRequest", new ChangePasswordRequest());

                // Fetch active available coupons for customer view
                try {
                    List<CouponDto> availableCoupons = couponService.getAvailableCoupons();
                    model.addAttribute("availableCoupons", availableCoupons);
                } catch (Exception ce) {
                    log.warn("Could not load coupons for profile: {}", ce.getMessage());
                    model.addAttribute("availableCoupons", java.util.Collections.emptyList());
                }

                return "profile";
            }
        } catch (Exception e) {
            log.error("Failed to load profile for ID {}: {}", profileId, e.getMessage());
            model.addAttribute("errorMsg", "Profile service is unavailable.");
        }
        return "error";
    }

    @GetMapping("/edit")
    public String editProfilePage(Model model, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        Long profileId = sessionService.getCurrentProfileId();
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        try {
            ApiResponse<UserProfileDto> response = profileClient.getProfileById(profileId);
            if (response != null && response.isSuccess() && response.getData() != null) {
                model.addAttribute("profile", response.getData());
                return "edit-profile";
            }
        } catch (Exception e) {
            log.error("Failed to load profile for edit: {}", e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/edit")
    public String updateProfile(
            @ModelAttribute("profile") UserProfileDto profileDto,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        Long profileId = sessionService.getCurrentProfileId();
        try {
            ApiResponse<UserProfileDto> response = profileClient.updateProfile(profileId, profileDto);
            if (response != null && response.isSuccess() && response.getData() != null) {
                UserProfileDto updated = response.getData();
                UserSession currentUser = sessionService.getCurrentUser();
                if (currentUser != null) {
                    currentUser.setFullName(updated.getFullName());
                    sessionService.setCurrentUser(currentUser);
                }
                redirectAttributes.addFlashAttribute("successMsg", "Profile updated successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Update failed: " + (response != null ? response.getMessage() : ""));
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Profile update failed: " + e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(
            @ModelAttribute("changePasswordRequest") ChangePasswordRequest request,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        if (request.getNewPassword() == null || request.getNewPassword().length() < 6) {
            redirectAttributes.addFlashAttribute("errorMsg", "New password must be at least 6 characters.");
            return "redirect:/profile";
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            redirectAttributes.addFlashAttribute("errorMsg", "New password and confirmation password do not match.");
            return "redirect:/profile";
        }

        Long profileId = sessionService.getCurrentProfileId();
        try {
            ApiResponse<Void> response = profileClient.changePassword(profileId, request);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Password successfully changed!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Failed: " + (response != null ? response.getMessage() : "Current password invalid"));
            }
        } catch (Exception e) {
            log.error("Change password error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to change password. Please verify current password.");
        }
        return "redirect:/profile";
    }

    @PostMapping("/address/add")
    public String addAddress(
            @ModelAttribute("newAddress") AddressDto addressDto,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        Long profileId = sessionService.getCurrentProfileId();
        try {
            ApiResponse<AddressDto> resp = profileClient.addAddress(profileId, addressDto);
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Address saved successfully.");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Failed to save address.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to add address: " + e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/address/edit/{addressId}")
    public String editAddress(
            @PathVariable Long addressId,
            @ModelAttribute AddressDto addressDto,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        Long profileId = sessionService.getCurrentProfileId();
        try {
            ApiResponse<AddressDto> resp = profileClient.updateAddress(profileId, addressId, addressDto);
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Address updated successfully.");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Failed to update address.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to update address: " + e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/address/delete/{addressId}")
    public String deleteAddress(
            @PathVariable Long addressId,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        Long profileId = sessionService.getCurrentProfileId();
        try {
            profileClient.deleteAddress(profileId, addressId);
            redirectAttributes.addFlashAttribute("successMsg", "Address removed successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to delete address: " + e.getMessage());
        }
        return "redirect:/profile";
    }
}
