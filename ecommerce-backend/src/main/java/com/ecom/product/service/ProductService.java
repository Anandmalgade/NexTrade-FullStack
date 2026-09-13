package com.ecom.product.service;

import java.util.List;

import com.ecom.product.dto.ProductDto;
import com.ecom.product.dto.ProductResponseDTO;

public interface ProductService {

    // 1. Create a product and link it to a Category and Vendor
    ProductDto addProduct(Long categoryId,Long vendorId,ProductDto productDto);

    // 2. Get all products (Public)
    List<ProductDto> getAllProducts();

    // 3. Get products by Category
    List<ProductDto> getProductByCategory(Long categoryId);
    // 4. Update product details
    ProductDto updateProduct(Long productId,ProductDto productDto);
    // 5. Delete a product
    String deleteProduct(Long productId);

    public ProductResponseDTO getAllProducts(Integer pageNum, Integer pageSize, String sortBy, String sortOrder);
}
