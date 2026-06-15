package com.ecom.exception;
import java.util.stream.Collectors;

import com.ecom.auth.dto.ApiResponse;
import com.ecom.auth.exception.PasswordResetException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ecom.auth.dto.AuthResponseDTO;
import com.ecom.auth.exception.AuthException;
import com.ecom.product.exception.APIException;
import com.ecom.product.exception.ResourceNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Using SLF4J (works with Log4j2) for professional logging
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 1. Handle ResourceNotFoundException (e.g., Product or User not found)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<APIError> handleResourceNotFound(ResourceNotFoundException ex) {
        logger.error("Resource Not Found: {}", ex.getMessage());
        APIError error = new APIError(ex.getMessage(), false);
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<AuthResponseDTO> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // This gets the "default message" from your @Pattern or @NotBlank annotations
        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        AuthResponseDTO response = AuthResponseDTO.builder()
                .message(errorMessage)
                .success(false)
                .build();

        return ResponseEntity.badRequest().body(response);
    }
    
    
    // 2. Handle AuthException (e.g., Invalid credentials, Locked account)
    @ExceptionHandler(AuthException.class)
    public ResponseEntity<APIError> handleAuthException(AuthException ex) {
        logger.warn("Authentication Failure: {}", ex.getMessage());
        APIError error = new APIError(ex.getMessage(), false);
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    // 3. Handle APIException (General business logic errors)
    @ExceptionHandler(APIException.class)
    public ResponseEntity<APIError> handleAPIException(APIException ex) {
        logger.error("API Business Error: {}", ex.getMessage());
        APIError error = new APIError(ex.getMessage(), false);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // 4. Global Catch-all for unexpected System Errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<APIError> handleGlobalException(Exception ex) {
        logger.error("SYSTEM ERROR OCCURRED: ", ex); // Logs the full stack trace for debugging
        APIError error = new APIError("An internal server error occurred. Please contact support.", false);
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(PasswordResetException.class)
    public ResponseEntity<APIError> passWordReset(PasswordResetException ex) {
        logger.error("Password Reset Error: {}", ex.getMessage());

        // Use APIError here so it matches the other handlers
        APIError error = new APIError(ex.getMessage(), false);

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
}