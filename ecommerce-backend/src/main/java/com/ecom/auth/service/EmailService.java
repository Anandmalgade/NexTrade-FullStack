package com.ecom.auth.service;

public interface EmailService {
    
    // Method to send the verification code to the user's email
    void sendOtpEmail(String toEmail, String otp);
    public void sendForgotPasswordEmail(String toEmail, String otp);
}