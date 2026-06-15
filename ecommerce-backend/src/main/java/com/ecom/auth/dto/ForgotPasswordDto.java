package com.ecom.auth.dto;

import lombok.Data;

@Data
public class ForgotPasswordDto {
    private String email;
    private String otp;
    private String newPassword;
}