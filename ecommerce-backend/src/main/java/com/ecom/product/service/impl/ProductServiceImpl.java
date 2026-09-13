package com.ecom.product.service.impl;

import com.ecom.exception.APIException;
import com.ecom.exception.ResourceNotFoundException;
import com.ecom.product.dto.ProductDto;
import com.ecom.product.dto.ProductResponseDTO;
import com.ecom.product.entity.Category;
import com.ecom.product.entity.Product;
import com.ecom.product.repository.CategoryRepository;
import com.ecom.product.repository.ProductRepository;
import com.ecom.product.service.ProductService;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class ProductServiceImpl implements ProductService {


    private final ProductRepository productRepository;
    private  final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;



    @Override
    public ProductDto addProduct(Long categoryId, Long vendorId, ProductDto productDto) {
        Category  category=categoryRepository.findById(categoryId)
                .orElseThrow(()->new ResourceNotFoundException("Category","categoryId",categoryId));

         List<Product>products=productRepository.findByVendorId(vendorId);

         boolean isDuplicate=products.stream().anyMatch(p->p.getProductName().equalsIgnoreCase(productDto.getProductName()));
          if(isDuplicate)
              throw new APIException("Product with name '" + productDto.getProductName() + "' already exists in your shop!");
        Product product=modelMapper.map(productDto,Product.class);

        product.setCategory(category);
        product.setVendorId(vendorId);

        if(product.getProductDiscount()!=null && product.getProductPrice()!=null){
            double discountAmount=(product.getProductPrice()*product.getSpecialPrice())/100;
            product.setSpecialPrice(discountAmount);
        }
        Product savedProduct=productRepository.save(product);
          return modelMapper.map(savedProduct,ProductDto.class);
    }

    @Override
    public List<ProductDto> getAllProducts() {

        List<Product>products=productRepository.findAll();

        if(products.isEmpty())
            throw new APIException("Products Not Found");

        List<ProductDto>dtos=products.stream().map(p1->modelMapper.map(p1, ProductDto.class)).toList();
        return dtos;
    }

    @Override
    public List<ProductDto> getProductByCategory(Long categoryId) {

        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

        List<Product>products=productRepository.findByCategoryCategoryId(categoryId);

        List<ProductDto>dtos=products.stream().map(p1->modelMapper.map(p1, ProductDto.class)).toList();
        return dtos;
    }

    @Override
    public ProductDto updateProduct(Long productId, ProductDto productDto) {
        Product productFromDB = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        // Update fields on the database entity
        productFromDB.setProductName(productDto.getProductName());
        productFromDB.setProductDescription(productDto.getProductDescription());
        productFromDB.setProductQuantity(productDto.getProductQuantity());
        productFromDB.setProductPrice(productDto.getProductPrice());
        productFromDB.setProductDiscount(productDto.getProductDiscount());

        // Recalculate Special Price
        if (productFromDB.getProductPrice() != null && productFromDB.getProductDiscount() != null) {
            double discountAmount = (productFromDB.getProductPrice() * productFromDB.getProductDiscount()) / 100;
            productFromDB.setSpecialPrice(productFromDB.getProductPrice() - discountAmount);
        } else {
            productFromDB.setSpecialPrice(productFromDB.getProductPrice());
        }

        Product updatedProduct = productRepository.save(productFromDB);


        return modelMapper.map(updatedProduct, ProductDto.class);
    }

    @Override
    public String deleteProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        productRepository.delete(product);
        return "Product with ID: " + productId + " deleted successfully.";

    }

    @Override
    public ProductResponseDTO getAllProducts(Integer pageNum, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNum, pageSize, sortByAndOrder);

        // Fetch paginated results from DB
        Page<Product> productPage = productRepository.findAll(pageDetails);

        List<ProductDto> productDTOs = productPage.getContent().stream()
                .map(this::convertToProductDTO)
                .collect(Collectors.toList());

        return new ProductResponseDTO(productDTOs, productPage);
    }

    public ProductDto convertToProductDTO(Product product) {
        return modelMapper.map(product, ProductDto.class);
    }
}
