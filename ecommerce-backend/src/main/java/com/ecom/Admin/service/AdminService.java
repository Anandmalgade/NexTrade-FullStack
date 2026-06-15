package com.ecom.Admin.service;

import com.ecom.vendor.entity.Vendor;
import java.util.List;

public interface AdminService {
    List<Vendor> getAllPendingVendors();
    String updateVendorStatus(Long vendorId, String status);
}