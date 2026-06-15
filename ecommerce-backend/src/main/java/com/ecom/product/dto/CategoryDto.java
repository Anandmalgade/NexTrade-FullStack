package com.ecom.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto {

    private Long categoryId;

    @NotBlank(message = "{Category.Name}")
    @Size(min = 3, message = "{Category.size}")
    private String categoryName;

    private String categoryDescription;

    private String categoryImage;
}