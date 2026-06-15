package com.ecom.vendor.controller;

import java.util.List;

import com.ecom.vendor.service.Impl.VendorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.vendor.DTO.VendorDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/vendor")
@RequiredArgsConstructor
public class VendorController {

	private final VendorService vendorService;

	/**
	 * REGISTER VENDOR WITH DOCUMENTS
	 * Consumes MULTIPART_FORM_DATA because we are sending Files + JSON
	 */
	@PostMapping(value = "/register/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<VendorDto> registerVendor(
			@PathVariable Long userId,
			@RequestPart("vendor") String vendorDtoJson,
			@RequestPart("gstCertificate") MultipartFile gstFile,
			@RequestPart("panCard") MultipartFile panFile) throws JsonProcessingException {

		// 1. Convert the JSON String from Angular into the VendorDto Object
		ObjectMapper objectMapper = new ObjectMapper();
		VendorDto vendorDto = objectMapper.readValue(vendorDtoJson, VendorDto.class);

		// 2. Call Service to handle Logic and File Storage
		VendorDto savedVendor = vendorService.registerVendor(vendorDto, userId, gstFile, panFile);

		return new ResponseEntity<>(savedVendor, HttpStatus.CREATED);
	}

	/**
	 * GET PENDING VENDORS (For Admin Dashboard)
	 */
	@GetMapping("/pending")
	public ResponseEntity<List<VendorDto>> getPendingVendors() {
		return ResponseEntity.ok(vendorService.getPendingVendors());
	}

	/**
	 * APPROVE VENDOR
	 */
	@PutMapping("/approve/{vendorId}")
	public ResponseEntity<String> approveVendor(@PathVariable Long vendorId) {
		String message = vendorService.approveVendor(vendorId);
		return ResponseEntity.ok(message);
	}

	/**
	 * GET VENDOR BY ID
	 */
	@GetMapping("/{vendorId}")
	public ResponseEntity<VendorDto> getVendorById(@PathVariable Long vendorId) {
		return ResponseEntity.ok(vendorService.getVendorById(vendorId));
	}

	/**
	 * GET ALL VENDORS
	 */
	@GetMapping("/all")
	public ResponseEntity<List<VendorDto>> getAllVendors() {
		return ResponseEntity.ok(vendorService.getAllVendors());
	}
}