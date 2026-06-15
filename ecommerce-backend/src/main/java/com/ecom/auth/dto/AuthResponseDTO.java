package com.ecom.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDTO {

	private String message;
    private String token;
    private String role;
    private boolean success;

    private Long userId;
    private String name;
    private String email;
    private String onboardingStatus;
}
