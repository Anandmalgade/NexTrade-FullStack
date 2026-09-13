package com.ecom.product.controller;

import com.ecom.product.dto.ProductDto;
import com.ecom.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminProductController {

   private final ProductService productService;

    @PostMapping("/categories/{categoryId}/vendor/{vendorId}/product")
    public ResponseEntity<ProductDto> addProduct(
            @PathVariable Long categoryId,
            @PathVariable Long vendorId,
            @Valid @RequestBody ProductDto productDto) {
        return new ResponseEntity<>(productService.addProduct(categoryId, vendorId, productDto), HttpStatus.CREATED);
    }

    @PutMapping("/products/{productId}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductDto productDto) {
        return ResponseEntity.ok(productService.updateProduct(productId, productDto));
    }

    @DeleteMapping("/products/{productId}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(productService.deleteProduct(productId));
    }

}
