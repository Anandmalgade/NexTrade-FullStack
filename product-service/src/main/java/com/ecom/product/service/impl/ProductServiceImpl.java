package com.ecom.product.service.impl;

import java.util.List;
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

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;
	private final ModelMapper modelMapper;

	@Value("${error.category.not_found:Category not found}")
	private String categoryNotFoundMsg;

	@Override
	public ProductDto addProduct(Long categoryId, Long vendorId, ProductDto productDto) {
		// 1. Fetch Category
		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

		// 2. Check duplicate product name for this specific vendor
		List<Product> products = productRepository.findByVendorId(vendorId);
		boolean isDuplicate = products.stream()
				.anyMatch(p -> p.getProductName().equalsIgnoreCase(productDto.getProductName()));

		if (isDuplicate) {
			throw new APIException("Product with name '" + productDto.getProductName() + "' already exists in your shop!");
		}

		Product product = convertToProductEntity(productDto);

		// 3. Set Relationships
		product.setCategory(category);
		product.setVendorId(vendorId);

		// 4. Calculate Special Price
		if (product.getProductPrice() != null && product.getProductDiscount() != null) {
			double discountAmount = (product.getProductPrice() * product.getProductDiscount()) / 100;
			product.setSpecialPrice(product.getProductPrice() - discountAmount);
		} else {
			product.setSpecialPrice(product.getProductPrice());
		}

		// 5. Save and Return
		Product savedProduct = productRepository.save(product);
		return convertToProductDTO(savedProduct);
	}

	@Override
	public List<ProductDto> getAllProducts() {
		List<Product> products = productRepository.findAll();
		return products.stream()
				.map(this::convertToProductDTO)
				.collect(Collectors.toList());
	}

	@Override
	public List<ProductDto> getProductByCategory(Long categoryId) {
		categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

		List<Product> products = productRepository.findByCategoryCategoryId(categoryId);
		return products.stream()
				.map(this::convertToProductDTO)
				.collect(Collectors.toList());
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
		return convertToProductDTO(updatedProduct);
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

	public Product convertToProductEntity(ProductDto productDto) {
		return modelMapper.map(productDto, Product.class);
	}

	public ProductDto convertToProductDTO(Product product) {
		return modelMapper.map(product, ProductDto.class);
	}
}