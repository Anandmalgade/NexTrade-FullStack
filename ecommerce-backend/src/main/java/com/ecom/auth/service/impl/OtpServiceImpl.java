package com.ecom.auth.service.impl;

import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.core.env.Environment; // Fixed Import
import org.springframework.stereotype.Service;

import com.ecom.auth.entity.Otp;
import com.ecom.auth.entity.User;
import com.ecom.auth.exception.AuthException; // Using your Custom Exception
import com.ecom.auth.repository.OtpRepository;
import com.ecom.auth.repository.UserRepository;
import com.ecom.auth.service.otpService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j // For AOP-style logging manual fallback if needed
public class OtpServiceImpl implements otpService {

    private final OtpRepository otpRepository;
    private final UserRepository userRepository;
    private final Environment env;
    
    @Override
    public String generateOtp(User user) {
        // Clean up existing OTPs for this user
        otpRepository.findByUserEmail(user.getEmail()).ifPresent(otpRepository::delete);
        
        // Generate 6-digit code (Zero-padded to ensure it's always 6 digits)
        String code = String.format("%06d", new Random().nextInt(999999));
        
        Otp otp = Otp.builder()
                .otpCode(code)
                .user(user)
                .expiryTime(LocalDateTime.now().plusMinutes(5))
                .build();
        
        otpRepository.save(otp);
        return code;
    }

    @Override
    public boolean validateOtp(String email, String otp) {
        // 1. Fetch OTP or throw custom exception with message from properties
        Otp otpEntity = otpRepository.findByUserEmail(email)
                .orElseThrow(() -> new AuthException(env.getProperty("error.otp.notfound")));

        // 2. Check Expiry
        if (otpEntity.getExpiryTime().isBefore(LocalDateTime.now())) {
            otpRepository.delete(otpEntity);
            throw new AuthException(env.getProperty("error.otp.expired"));
        }

        // 3. Check Code Match
        if (!otpEntity.getOtpCode().equals(otp)) {
            throw new AuthException(env.getProperty("error.otp.invalid"));
        }

        // 4. Success Flow
        User user = otpEntity.getUser();
        user.setEnabled(true);
        userRepository.save(user);
        
        // Delete OTP after successful use
        otpRepository.delete(otpEntity);
        
        return true;
    }

    @Override
    public void deleteOtpByUser(User user) {
        otpRepository.findByUserEmail(user.getEmail()).ifPresent(otpRepository::delete);
    }
}