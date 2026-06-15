package com.ecom.auth.controller;

import com.ecom.auth.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecom.auth.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * REGISTER
     * Accepts customer or vendor details and returns success status.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponseDTO response = authService.registerUser(request);
        return ResponseEntity.ok(response);
    }

    /**
     * VERIFY OTP
     * Accepts email and OTP code to enable the user account.
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResponseDTO> verifyOtp(@Valid @RequestBody VerifyOtpRequestDTO request) {
        AuthResponseDTO response = authService.verifyAccount(request);
        return ResponseEntity.ok(response);
    }

    /**
     * LOGIN
     * Authenticates user and returns a JWT token and user role.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        AuthResponseDTO response = authService.login(request);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword(@RequestParam String email) {
        authService.sendForgotPasswordOtp(email);

        return new ResponseEntity<>(
                new ApiResponse("OTP sent to your email successfully. Please check your inbox.", true),
                HttpStatus.OK
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(@RequestBody ForgotPasswordDto forgotPasswordDto) {
        authService.resetPassword(forgotPasswordDto);

        return new ResponseEntity<>(
                new ApiResponse("Your password has been reset successfully. You can now login.", true),
                HttpStatus.OK
        );
    }
}