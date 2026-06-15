package com.ecom.auth.service.impl;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.ecom.auth.service.EmailService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

	private final JavaMailSender mailSender;
	@Override
	@Async
	public void sendOtpEmail(String toEmail, String otp) {
		// TODO Auto-generated method stub
		SimpleMailMessage message=new SimpleMailMessage();
		message.setTo(toEmail);
		message.setSubject("Verify Your E-Commerce Acccount");
		message.setText("Welcome to Our NexTrade E-Commerce platform!\n\n"
				  +"Your verification code is: "+otp+"\n"+"This code is valid for 5 minutes.."
				);
		mailSender.send(message);
	}


	public void sendForgotPasswordEmail(String toEmail, String otp) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(toEmail);
		message.setSubject("Password Reset Request - Anand Digital Solutions");
		message.setText("Hello,\n\n"
				+ "We received a request to reset your password.\n"
				+ "Your OTP code is: " + otp + "\n\n"
				+ "This code is valid for 5 minutes. If you did not request this, please ignore this email.\n\n"
				+ "Regards,\nAnand Digital Solutions Team");
		mailSender.send(message);
	}

}
