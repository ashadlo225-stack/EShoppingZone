package com.eshoppingzone.profile.service;

import com.eshoppingzone.profile.dto.*;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    UserProfileResponse register(RegistrationRequest request);
    String forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
}
