package com.ecom.product.entity;

import java.util.List;

import com.ecom.product.entity.Product;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name ="categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long categoryId;
	
	@Column(unique = true,nullable = false,length = 100)
	private String categoryName;
	
	private String categoryDescription;
	
	private String categoryImage;
	
	
	@OneToMany(mappedBy ="category",cascade =CascadeType.ALL,fetch =FetchType.LAZY )
	private List<Product>products;
	
}
