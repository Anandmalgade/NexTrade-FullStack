package com.ecom.product.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecom.product.dto.CategoryDto;
import com.ecom.product.service.CategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api")
@RequiredArgsConstructor
public class CategoryController {

	private final CategoryService categoryService;
	

	// POST: Create a new category (Admin Task)
	@PostMapping("admin/category")
	public ResponseEntity<CategoryDto>createCategroy(@Valid @RequestBody CategoryDto categoryDto){
		
		CategoryDto dto=categoryService.createCategroy(categoryDto);
		return new ResponseEntity<CategoryDto>(dto,HttpStatus.CREATED);
	}
	// GET: Retrieve all categories (Public Task)
	@GetMapping("public/categories")
	public ResponseEntity<List<CategoryDto>> getAllCategories(){
		List<CategoryDto>list=categoryService.getAllCategories();
		return new ResponseEntity<List<CategoryDto>>(list,HttpStatus.OK);
	}
	
}
