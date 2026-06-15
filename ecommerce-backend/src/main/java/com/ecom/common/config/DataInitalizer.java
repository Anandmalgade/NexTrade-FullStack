package com.ecom.common.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ecom.auth.entity.Role;
import com.ecom.auth.entity.User;
import com.ecom.auth.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitalizer implements CommandLineRunner {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	@Override
	public void run(String... args) throws Exception {
		// TODO Auto-generated method stub
	   if(userRepository.findByRole(Role.ADMIN).isEmpty()) {
		   User admin=User.builder()
				   .email("admin@ecom.com")
				   .password(passwordEncoder.encode("Admin@123"))
				   .role(Role.ADMIN)
				   .enabled(true)
				   .build();
		     userRepository.save(admin);
		     System.out.println("Super Admin account created: admin@ecom.com");
	   }
	}
	
	
}
