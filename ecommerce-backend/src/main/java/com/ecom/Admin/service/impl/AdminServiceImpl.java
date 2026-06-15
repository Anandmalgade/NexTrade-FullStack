package com.ecom.Admin.service.impl;


import com.ecom.Admin.service.AdminService;
import com.ecom.product.exception.ResourceNotFoundException;
import com.ecom.vendor.entity.Vendor;
import com.ecom.vendor.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final VendorRepository vendorRepository;

    @Override
    public List<Vendor> getAllPendingVendors() {
        return vendorRepository.findByStatus("PENDING");
    }

    @Override
    @Transactional
    public String updateVendorStatus(Long vendorId, String status) {
        // 1. Find Vendor
        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new AuthenticationException("Vendor profile not found with ID: " + vendorId) {
                });

        // 2. Validate Status input to prevent random strings
        String upperStatus = status.toUpperCase();
        if (!upperStatus.equals("APPROVED") && !upperStatus.equals("REJECTED")) {
            throw new IllegalArgumentException("Invalid status. Only APPROVED or REJECTED are allowed.");
        }

        // 3. Update Status
        vendor.setStatus(upperStatus);
        vendorRepository.save(vendor);

        return "Vendor has been successfully " + upperStatus;
    }
}