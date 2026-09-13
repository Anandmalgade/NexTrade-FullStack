package com.ecom.product.service.impl;

import java.text.MessageFormat;
import java.util.List;
import java.util.stream.Collectors;

import com.ecom.exception.APIException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;

import com.ecom.product.dto.CategoryDto;
import com.ecom.product.entity.Category;

import com.ecom.product.repository.CategoryRepository;
import com.ecom.product.service.CategoryService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
@PropertySource("classpath:validation.properties")
public class CategoryServiceImpl implements CategoryService  {

    private final CategoryRepository categoryRepository;
    private final ModelMapper mapper;

    // Reading messages from application.properties
    @Value("${error.category.already_exists}")
    private String categoryExistsMsg;

    @Value("${error.category.list_empty}")
    private String categoryListEmptyMsg;

    @Override
    public CategoryDto createCategroy(CategoryDto categoryDto)  {


        categoryRepository.findByCategoryName(categoryDto.getCategoryName())
                .ifPresent(category -> {
                    String formattedMsg = MessageFormat.format(categoryExistsMsg, categoryDto.getCategoryName());
                    throw new APIException(

                            formattedMsg
                    );
                });
        Category category=convertDTOTOEntity(categoryDto);
        Category savedCategory=categoryRepository.save(category);


        return convertToDTO(savedCategory);
    }

    @Override
    public List<CategoryDto> getAllCategories() {
        // TODO Auto-generated method stub
        List<Category>list=categoryRepository.findAll();
        if(list.isEmpty())
            throw new APIException(categoryListEmptyMsg);

        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public Category convertDTOTOEntity(CategoryDto dto) {
        return mapper.map(dto, Category.class);
    }
    public CategoryDto convertToDTO(Category category) {
        return mapper.map(category,CategoryDto.class);
    }
}
