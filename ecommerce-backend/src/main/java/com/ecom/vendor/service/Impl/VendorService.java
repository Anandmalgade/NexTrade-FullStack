package com.ecom.vendor.service.Impl;

import java.util.List;

import com.ecom.vendor.DTO.VendorDto;
import org.springframework.web.multipart.MultipartFile;

public interface VendorService  {

	// This is the most important method to get your Product module working
    VendorDto registerVendor(VendorDto vendorDto, Long userId, MultipartFile gstFile, MultipartFile panFile);
    
    VendorDto getVendorById(Long vendorId);
    
    List<VendorDto> getAllVendors();
    public String approveVendor(Long vendorId);
    public List<VendorDto> getPendingVendors();
    
}
