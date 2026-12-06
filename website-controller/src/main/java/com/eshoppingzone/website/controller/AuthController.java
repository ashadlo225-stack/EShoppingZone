package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.ProfileClient;
import com.eshoppingzone.website.dto.*;
import com.eshoppingzone.website.service.WebSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final ProfileClient profileClient;
    private final WebSessionService sessionService;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect, Model model) {
        if (sessionService.isLoggedIn() && sessionService.getCurrentUser() != null) {
            if (sessionService.getCurrentUser().isAdmin()) {
                return "redirect:/admin";
            }
            if (sessionService.getCurrentUser().isDeliveryAgent()) {
                return "redirect:/delivery/pickups";
            }
            if (sessionService.getCurrentUser().isMerchant()) {
                return "redirect:/merchant/products";
            }
            return "redirect:/home";
        }
        model.addAttribute("loginRequest", new LoginRequest());
        model.addAttribute("redirect", redirect);
        return "login";
    }

    @PostMapping("/auth/login")
    public String processLogin(
            @Valid @ModelAttribute("loginRequest") LoginRequest request,
            BindingResult bindingResult,
            @RequestParam(required = false) String redirect,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "login";
        }

        try {
            ApiResponse<UserSession> response = profileClient.login(request);
            if (response != null && response.isSuccess() && response.getData() != null) {
                UserSession sessionUser = response.getData();
                sessionService.setCurrentUser(sessionUser);
                redirectAttributes.addFlashAttribute("successMsg", "Welcome back, " + sessionUser.getFullName() + "!");

                if (com.eshoppingzone.website.service.OAuthLoginService.isSafeLocalPath(redirect) && !redirect.contains("login")) {
                    return "redirect:" + redirect;
                }
                if (sessionUser.isAdmin()) {
                    return "redirect:/admin";
                }
                if (sessionUser.isDeliveryAgent()) {
                    return "redirect:/delivery/pickups";
                }
                if (sessionUser.isMerchant()) {
                    return "redirect:/merchant/products";
                }
                return "redirect:/products";
            } else {
                model.addAttribute("errorMsg", response != null ? response.getMessage() : "Invalid credentials");
                return "login";
            }
        } catch (feign.FeignException e) {
            log.warn("Login rejected by profile-service (HTTP {})", e.status());
            if (e.status() == 429) {
                // The account is temporarily locked after repeated failures; tell the user why.
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"message\"\\s*:\\s*\"([^\"]*)\"").matcher(e.contentUTF8());
                model.addAttribute("errorMsg", m.find() ? m.group(1) : "Too many failed login attempts. Please try again later.");
            } else {
                model.addAttribute("errorMsg", "Invalid email or password. Please check your credentials.");
            }
            return "login";
        } catch (Exception e) {
            log.error("Login failed: {}", e.getMessage());
            model.addAttribute("errorMsg", "Invalid email or password. Please check your credentials.");
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (sessionService.isLoggedIn()) {
            return "redirect:/home";
        }
        model.addAttribute("registrationRequest", new RegistrationRequest());
        return "register";
    }

    @PostMapping("/auth/register")
    public String processRegistration(
            @Valid @ModelAttribute("registrationRequest") RegistrationRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            ApiResponse<UserProfileDto> response = profileClient.register(request);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Registration successful! Please sign in with your credentials.");
                return "redirect:/login";
            } else {
                model.addAttribute("errorMsg", response != null ? response.getMessage() : "Registration failed");
                return "register";
            }
        } catch (Exception e) {
            log.error("Registration error: {}", e.getMessage());
            model.addAttribute("errorMsg", "Registration failed: " + e.getMessage());
            return "register";
        }
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage(Model model) {
        model.addAttribute("forgotRequest", new ForgotPasswordRequest());
        return "forgot-password";
    }

    @PostMapping("/auth/forgot-password")
    public String processForgotPassword(
            @ModelAttribute("forgotRequest") ForgotPasswordRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            model.addAttribute("errorMsg", "Please provide a valid email address.");
            return "forgot-password";
        }

        try {
            ApiResponse<String> response = profileClient.forgotPassword(request);
            if (response != null && response.isSuccess() && response.getData() != null) {
                String token = response.getData();
                model.addAttribute("emailSent", true);
                model.addAttribute("sentEmail", request.getEmail());
                model.addAttribute("resetLink", "/reset-password?token=" + token);
                model.addAttribute("successMsg", "Password reset email sent! Please check your inbox and click the reset link.");
                return "forgot-password";
            } else {
                model.addAttribute("errorMsg", response != null ? response.getMessage() : "Unable to process password reset request.");
                return "forgot-password";
            }
        } catch (Exception e) {
            log.error("Forgot password error: {}", e.getMessage());
            model.addAttribute("errorMsg", "Account with this email address was not found.");
            return "forgot-password";
        }
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(
            @RequestParam(required = false) String token,
            Model model) {
        ResetPasswordRequest req = new ResetPasswordRequest();
        req.setToken(token);
        model.addAttribute("resetRequest", req);
        return "reset-password";
    }

    @PostMapping("/auth/reset-password")
    public String processResetPassword(
            @ModelAttribute("resetRequest") ResetPasswordRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (request.getToken() == null || request.getToken().isBlank()) {
            model.addAttribute("errorMsg", "Reset token is missing or invalid.");
            return "reset-password";
        }

        if (request.getNewPassword() == null || request.getNewPassword().length() < 6) {
            model.addAttribute("errorMsg", "New password must be at least 6 characters.");
            return "reset-password";
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            model.addAttribute("errorMsg", "New password and confirmation password do not match.");
            return "reset-password";
        }

        try {
            ApiResponse<Void> response = profileClient.resetPassword(request);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Password has been successfully updated! You can now log in.");
                return "redirect:/login";
            } else {
                model.addAttribute("errorMsg", response != null ? response.getMessage() : "Password reset failed.");
                return "reset-password";
            }
        } catch (Exception e) {
            log.error("Reset password error: {}", e.getMessage());
            model.addAttribute("errorMsg", "Failed to reset password: " + e.getMessage());
            return "reset-password";
        }
    }

    @GetMapping("/logout")
    public String logout(RedirectAttributes redirectAttributes) {
        sessionService.logout();
        redirectAttributes.addFlashAttribute("successMsg", "You have been logged out successfully.");
        return "redirect:/login";
    }
}
