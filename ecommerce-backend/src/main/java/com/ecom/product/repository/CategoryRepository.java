package com.ecom.product.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.product.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category>findByCategoryName(String categoryName);
}
