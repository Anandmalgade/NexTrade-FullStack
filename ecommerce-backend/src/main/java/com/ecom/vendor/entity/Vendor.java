package com.ecom.vendor.entity;

import java.time.LocalDateTime;
import java.util.List;
import com.ecom.auth.entity.User;
import com.ecom.product.entity.Product;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "vendors")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vendor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long vendorId; 
    
    @NotBlank(message = "Shop name is required")
    private String shopName;
    
    @NotBlank(message = "GST number is required")
    @Column(unique = true, nullable = false)
    private String gstNumber; 

    @NotBlank(message = "PAN number is required")
    @Column(unique = true, nullable = false)
    private String panNumber;

    @Column(columnDefinition = "TEXT")
    private String shopAddress; 

    private String contactNumber; 

    // Verification Document URLs
    private String gstCertificateUrl;
    private String panCardUrl;

    // Status Management
    private boolean isApproved = false;
    private String status = "PENDING"; // Values: PENDING, APPROVED, REJECTED

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt; 
    
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;
    
    @OneToMany(mappedBy = "vendor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Product> products; 
}