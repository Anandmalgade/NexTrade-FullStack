package com.ecom.auth.service;

import com.ecom.auth.entity.User;

public interface otpService {

	String generateOtp(User user);
	boolean validateOtp(String email,String otp);
	void deleteOtpByUser(User user);
}
