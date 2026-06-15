package com.ecom.auth.exception;

//Custom exception for all Authentication related errors
public class AuthException extends RuntimeException {
 public AuthException(String message) {
     super(message);
 }
}