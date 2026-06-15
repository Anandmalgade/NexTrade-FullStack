package com.ecom.auth.service;

import com.ecom.auth.dto.*;

public interface AuthService {

	// Handles registration for ADMIN, VENDOR, and CUSTOMER
	AuthResponseDTO registerUser(RegisterRequest request);
    
    AuthResponseDTO verifyAccount(VerifyOtpRequestDTO request);
    AuthResponseDTO login(LoginRequestDTO request);

    void sendForgotPasswordOtp(String email);
    void resetPassword(ForgotPasswordDto forgotPasswordDto);
}
