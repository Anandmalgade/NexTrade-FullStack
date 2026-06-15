package com.ecom.vendor.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorDto {

    private long vendorId;

    @NotBlank(message = "Shop name is required")
    private String shopName;

    @NotBlank(message = "GST number is required")
    @Pattern(regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$", 
             message = "Invalid GST format")
    private String gstNumber;

    @NotBlank(message = "PAN number is required")
    @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", 
             message = "Invalid PAN format")
    private String panNumber;

    @NotBlank(message = "Shop address is required")
    private String shopAddress;

    @NotBlank(message = "Contact number is required")
    private String contactNumber;

    // Documentation Links
    private String gstCertificateUrl;
    private String panCardUrl;

    // Status Fields (Sent to Frontend)
    private String status; 
    private boolean isApproved;
    private LocalDateTime createdAt;

    // Extra field to show Owner Info on the Admin Dashboard
    private String ownerEmail; 
    private String ownerName;
}