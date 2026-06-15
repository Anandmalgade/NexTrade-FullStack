package com.ecom.Admin.controller;


import com.ecom.Admin.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/vendors/pending")
    public ResponseEntity<?> getPendingVendors() {
        return ResponseEntity.ok(adminService.getAllPendingVendors());
    }

    @PutMapping("/vendors/{vendorId}/status")
    public ResponseEntity<?> updateVendorStatus(
            @PathVariable Long vendorId,
            @RequestParam String status) {

        String result = adminService.updateVendorStatus(vendorId, status);
        return ResponseEntity.ok(result);
    }
}