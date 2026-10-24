package com.example.finance.common.exception;

public class InvalidCurrencyException extends RuntimeException {

    public InvalidCurrencyException() {
        super("The currency code is not supported.");
    }
}