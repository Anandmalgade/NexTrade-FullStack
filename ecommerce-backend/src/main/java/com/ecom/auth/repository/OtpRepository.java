package com.ecom.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.auth.entity.Otp;
import com.ecom.auth.entity.User;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

public interface OtpRepository extends JpaRepository<Otp,Long> {

	@Modifying
	@Transactional
	void deleteByUser(User user);//to clear old otps
	Optional<Otp> findByUserEmail(String email);
	Optional<Otp> findByUser(User user);
}
