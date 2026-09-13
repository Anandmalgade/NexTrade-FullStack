package com.ecom.product.service;

import java.util.List;

import com.ecom.product.dto.CategoryDto;

public interface CategoryService {

    CategoryDto createCategroy(CategoryDto categoryDto);
    List<CategoryDto>getAllCategories();
}
