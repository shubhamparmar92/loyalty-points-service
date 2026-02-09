package com.ecommerce.loyalty.exception;

public class InvalidRedemptionException extends RuntimeException {
    public InvalidRedemptionException(String message) {
        super(message);
    }
}