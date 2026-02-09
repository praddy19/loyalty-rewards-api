package com.ecommerce.loyalty.exception;

public class InvalidPointsAmountException extends RuntimeException {
    public InvalidPointsAmountException(String message) {
        super(message);
    }
}