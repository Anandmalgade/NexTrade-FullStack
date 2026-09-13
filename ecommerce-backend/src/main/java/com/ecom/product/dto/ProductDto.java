package com.ecom.product.dto;

import com.ecom.product.entity.Category;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data


public class ProductDto {



    private Long productId;
    private String productName;
    private String productDescription;
    private Integer productQuantity;
    private Double productPrice;
    private Double productDiscount;
    private Double specialPrice;
    private String productImage;


    private Long categoryId;
    private Long vendorId;

}
