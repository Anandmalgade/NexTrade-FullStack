package com.ecom.product.service.impl;

import java.util.ArrayList;

import java.util.List;
import java.util.SortedMap;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.ecom.product.dto.ProductDto;
import com.ecom.product.dto.ProductResponseDTO;
import com.ecom.product.entity.Category;
import com.ecom.product.entity.Product;
import com.ecom.product.exception.APIException;
import com.ecom.product.exception.ResourceNotFoundException;
import com.ecom.product.repository.CategoryRepository;
import com.ecom.product.repository.ProductRepository;
import com.ecom.product.service.ProductService;
import com.ecom.vendor.entity.Vendor;
import com.ecom.vendor.repository.VendorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProudctServiceImpl  implements ProductService{

	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;
	private final VendorRepository vendorRepository;
	private final ModelMapper modelMapper;
	
	@Value("${error.category.not_found}")
    private String categoryNotFoundMsg;
	
	
	@Override
	public ProductDto addProduct(Long categoryId, Long vendorId, ProductDto productDto) {
		// TODO Auto-generated method stub
		// 1. Fetch Category or throw custom exception
		Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));
		
		// 2. Fetch Vendor or throw custom exception
		Vendor vendor=vendorRepository.findById(vendorId)
			.orElseThrow(()->new ResourceNotFoundException("Vendor","VendorId", vendorId));
		   
		// 3.  Check for duplicate product name for this specific vendor
	    List<Product> products = productRepository.findByVendorVendorId(vendorId);
	    boolean isDuplicate = products.stream()
	            .anyMatch(p -> p.getProductName().equalsIgnoreCase(productDto.getProductName()));

	    if (isDuplicate) {
	        throw new APIException("Product with name '" + productDto.getProductName() + "' already exists in your shop!");
	    }
		
	    if (!vendor.isApproved()) {
	        throw new APIException("Your vendor account is pending admin approval. You cannot add products yet.");
	    }
	    
		Product product=convertToProductEntity(productDto);
		// 4. Set Relationships
		product.setCategory(category);
		product.setVendor(vendor);
		
		// 5. Business Logic: Calculate Special Price
		double discountAmount=(product.getProductPrice()*product.getProductDiscount())/100;
		product.setSpecialPrice(product.getProductPrice()-discountAmount);
		// 6. Save and Return
		Product savedProduct=productRepository.save(product);
		return convertToProductDTO(savedProduct);
	}

	@Override
	public List<ProductDto> getAllProducts() {
		// TODO Auto-generated method stub
		List<Product>products=productRepository.findAll();
		List<ProductDto>dto=new ArrayList<>();
		for(Product d:products) {
			dto.add(convertToProductDTO(d));
		}
		return dto;
	}

	@Override
	public List<ProductDto> getProductByCategory(Long categoryId) {
		// TODO Auto-generated method stub
		categoryRepository.findById(categoryId)
		.orElseThrow(()->new ResourceNotFoundException("Category", "categoryId", categoryId));
		  List<Product>products=productRepository.findByCategoryCategoryId(categoryId);
		
		  return products.stream().map(product->modelMapper.map(product,ProductDto.class))
				  .collect(Collectors.toList());
	}

	@Override
	public ProductDto updateProduct(Long productId, ProductDto productDto) {
		// TODO Auto-generated method stub
		Product productFromDB=productRepository.findById(productId)
				.orElseThrow(()->new ResourceNotFoundException("Product", "productId", productId));
		productDto.setProductName(productDto.getProductName());
		productDto.setProductDescription(productDto.getProductDescription());
		productDto.setProductQuantity(productDto.getProductQuantity());
		productDto.setProductDiscount(productDto.getProductDiscount());
		
		// Recalculate Special Price
        double discountAmount = (productFromDB.getProductPrice() * productFromDB.getProductDiscount()) / 100;
        productFromDB.setSpecialPrice(productFromDB.getProductPrice() - discountAmount);
		Product updatedProduct=productRepository.save(productFromDB);
		return convertToProductDTO(updatedProduct);
	}

	@Override
	public String deleteProduct(Long productId) {
		Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        productRepository.delete(product);
        return "Product with ID: " + productId + " deleted successfully.";
    }
		
	public Product convertToProductEntity(ProductDto productDto) {
		return modelMapper.map(productDto,Product.class);
	}
	public ProductDto convertToProductDTO(Product product) {
		return modelMapper.map(product,ProductDto.class);
	}

	@Override
	public ProductResponseDTO getAllProducts(Integer pageNum, Integer pageSize, String sortBy, String sortOrder) {
	    Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") 
	        ? Sort.by(sortBy).ascending() 
	        : Sort.by(sortBy).descending();

	    Pageable pageDetails = PageRequest.of(pageNum, pageSize, sortByAndOrder);

	    // CRITICAL: Only fetch products where the Vendor is approved!
	    Page<Product> productPage = productRepository.findByVendorIsApprovedTrue(pageDetails);

	    List<Product> products = productPage.getContent();
	    
	    // Map to DTOs...
	    List<ProductDto> productDTOs = products.stream()
	            .map(p -> modelMapper.map(p, ProductDto.class))
	            .collect(Collectors.toList());

	    return new ProductResponseDTO(productDTOs, productPage);
	}

}
