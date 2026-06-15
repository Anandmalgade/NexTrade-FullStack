package com.ecom.auth.service.impl;

import com.ecom.auth.dto.*;
import com.ecom.auth.entity.Otp;
import com.ecom.auth.entity.Role;
import com.ecom.auth.entity.User;
import com.ecom.auth.exception.AuthException;
import com.ecom.auth.exception.PasswordResetException;
import com.ecom.auth.repository.OtpRepository;
import com.ecom.auth.repository.UserRepository;
import com.ecom.auth.security.JwtUtils;
import com.ecom.auth.service.AuthService;
import com.ecom.auth.service.EmailService;
import com.ecom.auth.service.otpService;
import com.ecom.product.exception.APIException;
import com.ecom.product.exception.ResourceNotFoundException;
import com.ecom.vendor.entity.Vendor;
import com.ecom.vendor.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final VendorRepository vendorRepository;
    private final PasswordEncoder passwordEncoder;
    private final otpService otpService;
    private final EmailService emailService;
    private final JwtUtils jwtUtils;
    private final Environment env;
    private final OtpRepository otpRepository;

    /**
     * REGISTER USER
     * Handles both Customer and Vendor registration.
     * Uses @Transactional to ensure that if Email fails, the DB record rolls back.
     */
    @Override
    @Transactional
    public AuthResponseDTO registerUser(RegisterRequest request) {
        // 1. Check for duplicate email
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new AuthException(env.getProperty("error.user.exists"));
        }

        // 2. Create User Entity (Generic for all roles)
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.valueOf(request.getRole().toUpperCase()))
                .enabled(false) // Account must be verified via OTP first
                .build();

        User savedUser = userRepository.save(user);

        // 3. Generate OTP and Send Email 
        // This is now the only "Side Effect" of registration
        String otpCode = otpService.generateOtp(savedUser);
        emailService.sendOtpEmail(savedUser.getEmail(), otpCode);

        // 4. Return success message
        // The user ID is now in the DB, but no Vendor profile is created yet.
        return AuthResponseDTO.builder()
                .message(env.getProperty("success.register"))
                .success(true)
                .build();
    }

    /**
     * VERIFY OTP
     * Validates the 6-digit code and enables the account.
     */
    @Override
    @Transactional
    public AuthResponseDTO verifyAccount(VerifyOtpRequestDTO request) {
        // This method in otpServiceImpl now throws AuthException if OTP is invalid/expired
        otpService.validateOtp(request.getEmail(), request.getOtp());

        return AuthResponseDTO.builder()
                .message(env.getProperty("success.verify"))
                .success(true)
                .build();
    }

    /**
     * LOGIN
     * Verifies credentials, checks verification status, and returns JWT.
     */
    @Override
    public AuthResponseDTO login(LoginRequestDTO request) {
        // 1. Find user
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AuthException(env.getProperty("error.login.invalid")));

        // 2. Check if verified
        if (!user.isEnabled()) {
            throw new AuthException(env.getProperty("error.account.not.verified"));
        }

        // 3. Check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthException(env.getProperty("error.login.invalid"));
        }

        // 4. Generate JWT
       String token= jwtUtils.generateToken(user.getEmail(), user.getRole().name());



        String status = "NONE";
        if (user.getRole() == Role.VENDOR) {
            status = vendorRepository.findByUser(user)
                    .map(Vendor::getStatus)
                    .orElse("NOT_REGISTERED"); // Matches "NEW" or "NOT_REGISTERED"
        }

        // 5. Return FULL response
        return AuthResponseDTO.builder()
                .token(token)
                .role(user.getRole().name())
                .userId(user.getId())
                .email(user.getEmail())
                .onboardingStatus(status) // <--- ADD THIS LINE HERE
                .name(user.getEmail().split("@")[0])
                .message("Welcome back! Login successful.")
                .success(true)
                .build();
    }

    @Override
    @Transactional
    public void sendForgotPasswordOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new PasswordResetException("User not found with email: " + email));

        String code = String.valueOf(new Random().nextInt(900000) + 100000);

        // Try to find existing OTP, otherwise create new one
        Otp otp = otpRepository.findByUserEmail(email).orElse(new Otp());

        otp.setOtpCode(code);
        otp.setUser(user);
        otp.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        otpRepository.save(otp);
        emailService.sendForgotPasswordEmail(email, code);
    }

    @Override
    @Transactional
    public void resetPassword(ForgotPasswordDto forgotPasswordDto) {
        // 1. Find User
        User user = userRepository.findByEmail(forgotPasswordDto.getEmail())
                .orElseThrow(() -> new PasswordResetException("User not found with email: " + forgotPasswordDto.getEmail()));

        // 2. Find OTP
        Otp otp = otpRepository.findByUserEmail(forgotPasswordDto.getEmail())
                .orElseThrow(() -> new PasswordResetException("No active password reset request found for this email."));

        // 3. Validation
        if (!otp.getOtpCode().equals(forgotPasswordDto.getOtp())) {
            throw new PasswordResetException("Invalid OTP code.");
        }

        if (otp.getExpiryTime().isBefore(LocalDateTime.now())) {
            otpRepository.delete(otp);
            throw new PasswordResetException("OTP has expired. Please request a new one.");
        }

        // 4. Update Password
        user.setPassword(passwordEncoder.encode(forgotPasswordDto.getNewPassword()));
        userRepository.save(user);

        // 5. Cleanup
        otpRepository.delete(otp);
    }
}