package com.ecom.product.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResourceNotFoundException extends RuntimeException {
	private String resourceName;
    private String fieldName;
    private String fieldValue;
    private Long fieldValueLong;
    
	public ResourceNotFoundException(String resourceName, String fieldName, Long fieldValueLong) {
        super(String.format("%s not found with %s : %d", resourceName, fieldName, fieldValueLong));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValueLong = fieldValueLong;
    }
	
	
}
