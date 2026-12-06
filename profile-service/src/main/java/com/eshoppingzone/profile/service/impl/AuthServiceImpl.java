package com.eshoppingzone.profile.service.impl;

import com.eshoppingzone.profile.dto.*;
import com.eshoppingzone.profile.entity.PasswordResetToken;
import com.eshoppingzone.profile.entity.Role;
import com.eshoppingzone.profile.entity.UserProfile;
import com.eshoppingzone.profile.exception.InvalidRequestException;
import com.eshoppingzone.profile.exception.ResourceNotFoundException;
import com.eshoppingzone.profile.exception.TooManyAttemptsException;
import com.eshoppingzone.profile.security.LoginAttemptService;
import org.springframework.security.authentication.BadCredentialsException;
import com.eshoppingzone.profile.repository.PasswordResetTokenRepository;
import com.eshoppingzone.profile.repository.UserProfileRepository;
import com.eshoppingzone.profile.security.JwtService;
import com.eshoppingzone.profile.service.AuthService;
import com.eshoppingzone.profile.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AuthenticationManager authenticationManager;
    private final UserProfileRepository profileRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final ProfileService profileService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final com.eshoppingzone.profile.service.EmailService emailService;
    private final LoginAttemptService loginAttemptService;

    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("Attempting authentication for email: {}", request.getEmail());

        long lockedMinutes = loginAttemptService.minutesLocked(request.getEmail());
        if (lockedMinutes > 0) {
            throw new TooManyAttemptsException("Too many failed login attempts. Please try again in "
                    + lockedMinutes + " minute(s).");
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (BadCredentialsException e) {
            loginAttemptService.recordFailure(request.getEmail());
            throw e;
        }
        loginAttemptService.recordSuccess(request.getEmail());

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        UserProfile userProfile = profileRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidRequestException("User profile not found"));

        if (userProfile.getAccountStatus() == com.eshoppingzone.profile.entity.AccountStatus.BLOCKED) {
            throw new InvalidRequestException("Your account has been blocked by the administrator.");
        }
        if (userProfile.getAccountStatus() == com.eshoppingzone.profile.entity.AccountStatus.INACTIVE) {
            throw new InvalidRequestException("Your account is currently inactive. Please contact administrator.");
        }
        if (userProfile.getRole() == Role.MERCHANT && userProfile.getApprovalStatus() == com.eshoppingzone.profile.entity.ApprovalStatus.REJECTED) {
            throw new InvalidRequestException("Your merchant application has been rejected by administrator.");
        }

        String token = jwtService.generateToken(userDetails, userProfile.getProfileId(), userProfile.getRole().name());

        log.info("User {} logged in successfully with role {}", request.getEmail(), userProfile.getRole());

        return LoginResponse.builder()
                .success(true)
                .message("Login successful")
                .token(token)
                .profileId(userProfile.getProfileId())
                .fullName(userProfile.getFullName())
                .email(userProfile.getEmail())
                .role(userProfile.getRole())
                .build();
    }

    @Override
    public UserProfileResponse register(RegistrationRequest request) {
        log.info("Registering customer account for email: {}", request.getEmail());

        UserProfileRequest profileRequest = UserProfileRequest.builder()
                .fullName(request.getFullName())
                .image(request.getImage())
                .email(request.getEmail())
                .mobileNumber(request.getMobileNumber())
                .about(request.getAbout())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .password(request.getPassword())
                .role(request.getRole() != null ? request.getRole() : Role.CUSTOMER)
                .build();

        return profileService.createProfile(profileRequest, profileRequest.getRole());
    }

    @Override
    @Transactional
    public String forgotPassword(ForgotPasswordRequest request) {
        UserProfile user = profileRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("No account found with email: " + request.getEmail()));

        // Delete any existing reset token for this user
        tokenRepository.deleteByUserProfile(user);

        // Generate token valid for 30 minutes
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .userProfile(user)
                .expiryDate(LocalDateTime.now().plusMinutes(30))
                .build();

        tokenRepository.save(resetToken);
        log.info("Generated password reset token for user {}: {}", user.getEmail(), token);

        // Send Email with reset link
        emailService.sendPasswordResetEmail(user.getEmail(), user.getFullName(), token);

        return token;
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new InvalidRequestException("Invalid or expired password reset token."));

        if (resetToken.isExpired()) {
            tokenRepository.delete(resetToken);
            throw new InvalidRequestException("Password reset token has expired. Please request a new one.");
        }

        UserProfile user = resetToken.getUserProfile();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        profileRepository.save(user);

        // Clean up token after successful reset
        tokenRepository.delete(resetToken);
        log.info("Password successfully reset for user {}", user.getEmail());
    }
}
