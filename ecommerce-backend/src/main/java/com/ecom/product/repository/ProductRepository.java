package com.ecom.product.repository;


import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product,Long>{

	List<Product>findByCategoryCategoryId(Long categoryId);
	List<Product>findByVendorVendorId(Long vendorId);
	Page<Product>findByVendorIsApprovedTrue(Pageable pageable);
}
