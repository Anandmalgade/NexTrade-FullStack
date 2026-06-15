package com.ecom.vendor.service.Impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.auth.entity.Role;
import com.ecom.auth.entity.User;
import com.ecom.auth.repository.UserRepository;
import com.ecom.product.exception.APIException;
import com.ecom.product.exception.ResourceNotFoundException;
import com.ecom.vendor.DTO.VendorDto;
import com.ecom.vendor.entity.Vendor;
import com.ecom.vendor.repository.VendorRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    // Matches the key in your application.properties exactly
    @Value("${file.upload-dir:uploads/vendors/}")
    private String uploadDir;

    @Override
    @Transactional
    public VendorDto registerVendor(VendorDto vendorDto, Long userId, MultipartFile gstFile, MultipartFile panFile) {

        // 1. Find the User
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // 2. Security: Role Check
        if (user.getRole() != Role.VENDOR) {
            throw new APIException("Only users with the VENDOR role can register a shop!");
        }

        // 3. Business Logic: Unique GST & PAN Check
        if (vendorRepository.findByGstNumber(vendorDto.getGstNumber()).isPresent()) {
            throw new APIException("A shop with this GST Number already exists!");
        }

        if (vendorRepository.findByPanNumber(vendorDto.getPanNumber()).isPresent()) {
            throw new APIException("A shop with this PAN Number already exists!");
        }

        // 4. Handle Document Uploads using the local project path
        String gstFileName = uploadDocument(gstFile, "GST");
        String panFileName = uploadDocument(panFile, "PAN");

        // 5. Map and Initialize
        Vendor vendor = modelMapper.map(vendorDto, Vendor.class);
        vendor.setUser(user);
        vendor.setGstCertificateUrl(gstFileName);
        vendor.setPanCardUrl(panFileName);
        vendor.setApproved(false);
        vendor.setStatus("PENDING");

        Vendor savedVendor = vendorRepository.save(vendor);
        return modelMapper.map(savedVendor, VendorDto.class);
    }

    @Override
    @Transactional
    public String approveVendor(Long vendorId) {
        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", "id", vendorId));

        if (vendor.isApproved()) {
            throw new APIException("Vendor is already approved.");
        }

        vendor.setApproved(true);
        vendor.setStatus("APPROVED");
        vendorRepository.save(vendor);

        return "Vendor '" + vendor.getShopName() + "' approved successfully!";
    }

    @Override
    public List<VendorDto> getPendingVendors() {
        return vendorRepository.findByStatus("PENDING").stream()
                .map(v -> {
                    VendorDto dto = modelMapper.map(v, VendorDto.class);
                    // Ensure the owner email is included for the Admin Dashboard
                    if (v.getUser() != null) {
                        dto.setOwnerEmail(v.getUser().getEmail());
                    }
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public VendorDto getVendorById(Long vendorId) {
        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", "vendorId", vendorId));
        return modelMapper.map(vendor, VendorDto.class);
    }

    @Override
    public List<VendorDto> getAllVendors() {
        return vendorRepository.findAll().stream()
                .map(v -> modelMapper.map(v, VendorDto.class))
                .collect(Collectors.toList());
    }

    /**
     * Helper Method to Save Files strictly inside the project root
     */
    private String uploadDocument(MultipartFile file, String docType) {
        if (file == null || file.isEmpty()) {
            throw new APIException(docType + " file is required!");
        }

        try {
            // Get the absolute path to the NexTrade-Backend folder
            String projectRoot = System.getProperty("user.dir");

            // Create the absolute path to the uploads directory inside the project
            Path path = Paths.get(projectRoot, uploadDir).normalize();

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            // Generate unique file name
            String originalFileName = file.getOriginalFilename();
            String extension = originalFileName != null ? originalFileName.substring(originalFileName.lastIndexOf(".")) : ".jpg";
            String fileName = docType + "_" + UUID.randomUUID().toString() + extension;

            // Save the file
            Path filePath = path.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return fileName;
        } catch (IOException e) {
            throw new APIException("Could not store " + docType + " file in project directory: " + e.getMessage());
        }
    }
}