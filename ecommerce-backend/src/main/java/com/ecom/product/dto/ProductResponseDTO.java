package com.ecom.product.dto;

import com.ecom.product.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDTO {
    private List<ProductDto> content; // The actual list of products
    private Integer pageNumber;        // Current page (e.g., 0)
    private Integer pageSize;          // Items per page (e.g., 10)
    private Long totalElements;        // Total products in DB (e.g., 500)
    private Integer totalPages;         // Total pages available (e.g., 50)
    private boolean lastPage;          // Is this the end of the list?

    public ProductResponseDTO(List<ProductDto> content, Page<Product> productPage) {
        this.content = content;
        this.pageNumber = productPage.getNumber();
        this.pageSize = productPage.getSize();
        this.totalElements = productPage.getTotalElements();
        this.totalPages = productPage.getTotalPages();
        this.lastPage = productPage.isLast();
    }

}