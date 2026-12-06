package com.eshoppingzone.website.service;

import com.eshoppingzone.website.client.ProfileClient;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.RegistrationRequest;
import com.eshoppingzone.website.dto.UserProfileDto;
import com.eshoppingzone.website.dto.UserSession;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

/**
 * Shared tail of every social login: find the profile for a provider-verified email (or create a
 * customer profile for it), start the web session and pick the landing page for the role.
 */
@Service
@RequiredArgsConstructor
public class OAuthLoginService {

    private static final Logger log = LoggerFactory.getLogger(OAuthLoginService.class);

    private final ProfileClient profileClient;
    private final WebSessionService sessionService;

    /**
     * @param provider display name such as "Google" or "GitHub"
     * @param email    an email the provider has verified
     * @return the redirect view name
     */
    public String completeLogin(String provider, String email, String fullName, String avatarUrl, String bio,
                                String redirect, RedirectAttributes redirectAttributes) {
        try {
            UserProfileDto profile = findProfile(email);

            if (profile == null) {
                String randomPass = provider.substring(0, 2).toUpperCase() + "_" + UUID.randomUUID().toString().substring(0, 12) + "!A1";
                RegistrationRequest regReq = RegistrationRequest.builder()
                        .fullName(fullName)
                        .email(email)
                        .password(randomPass)
                        .mobileNumber(9000000000L + (long) (Math.random() * 999999999L))
                        .gender("Other")
                        .image(avatarUrl)
                        .about(bio != null ? bio : "Signed in with " + provider)
                        .build();

                ApiResponse<UserProfileDto> regResp = profileClient.register(regReq);
                if (regResp != null && regResp.isSuccess() && regResp.getData() != null) {
                    profile = regResp.getData();
                }
            }

            if (profile == null) {
                redirectAttributes.addFlashAttribute("errorMsg", "Could not establish user profile from your " + provider + " account.");
                return "redirect:/login";
            }

            UserSession sessionUser = UserSession.builder()
                    .profileId(profile.getProfileId())
                    .fullName(profile.getFullName())
                    .email(profile.getEmail())
                    .role(profile.getRole())
                    .image(profile.getImage())
                    .token(provider.toUpperCase() + "_OAUTH_SESSION_" + UUID.randomUUID())
                    .build();

            sessionService.setCurrentUser(sessionUser);
            redirectAttributes.addFlashAttribute("successMsg",
                    "Welcome, " + sessionUser.getFullName() + "! Signed in with " + provider + " ✅");
            return landingPage(sessionUser, redirect);
        } catch (Exception e) {
            log.error("{} user sync error: {}", provider, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMsg", provider + " login failed: " + e.getMessage());
            return "redirect:/login";
        }
    }

    private UserProfileDto findProfile(String email) {
        try {
            ApiResponse<UserProfileDto> existing = profileClient.getProfileByEmail(email);
            if (existing != null && existing.isSuccess() && existing.getData() != null) {
                return existing.getData();
            }
        } catch (Exception ignored) {
            // Not found: the caller registers a new customer
        }
        return null;
    }

    private String landingPage(UserSession user, String redirect) {
        if (isSafeLocalPath(redirect) && !redirect.contains("login")) {
            return "redirect:" + redirect;
        }
        if (user.isAdmin()) {
            return "redirect:/admin";
        }
        if (user.isDeliveryAgent()) {
            return "redirect:/orders";
        }
        if (user.isMerchant()) {
            return "redirect:/merchant/products";
        }
        return "redirect:/products";
    }

    /** Only same-site paths are allowed as a post-login target, so the login cannot be used as an open redirect. */
    public static boolean isSafeLocalPath(String path) {
        return path != null && path.startsWith("/") && !path.startsWith("//") && !path.contains("\\") && !path.contains("://");
    }
}
