package com.ecom.product.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    @Column(nullable = false)
    private String productName;

    private String productDescription;

    private Integer productQuantity;

    private Double productPrice;

    private Double productDiscount;

    private Double specialPrice; // Calculated price (Price - Discount)

    private String productImage;

    // Relationship 1: Many products belong to one Category
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;


    // Cross-Service Reference: Store raw vendor ID instead of JPA entity reference
    @Column(name = "vendor_id", nullable = false)
    private Long vendorId;
}