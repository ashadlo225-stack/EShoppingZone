package com.eshoppingzone.profile.service;

public interface EmailService {
    void sendPasswordResetEmail(String recipientEmail, String recipientName, String resetToken);
}
