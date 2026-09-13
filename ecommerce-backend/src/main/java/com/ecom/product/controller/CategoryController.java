package com.ecom.product.controller;

import com.ecom.product.dto.CategoryDto;
import com.ecom.product.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CategoryController {

    private  final CategoryService categoryService;

    @PostMapping("/admin")
    public ResponseEntity<CategoryDto>createCategory( @Valid @RequestBody CategoryDto categoryDto){

        CategoryDto dto=categoryService.createCategroy(categoryDto);

        return  new ResponseEntity<>(dto, HttpStatus.CREATED);
    }

    @GetMapping("/public")
    public ResponseEntity<List<CategoryDto>>getAllCategories(){

         return new ResponseEntity<>(categoryService.getAllCategories(),HttpStatus.OK);
    }

}
