package com.ecom.vendor.repository;

import java.util.List;
import java.util.Optional;

import com.ecom.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.vendor.entity.Vendor;

public interface VendorRepository extends JpaRepository<Vendor,Long> {

	Optional<Vendor>findByUserId(Long userId);
	Optional<Vendor>findByGstNumber(String gstNumber);
    Optional<Vendor> findByPanNumber(String panNumber); // Add this
    List<Vendor> findByStatus(String status); // Add this
    Optional<Vendor> findByUser(User user);
}
