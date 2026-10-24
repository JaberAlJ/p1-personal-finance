package com.example.finance.common.exception;

public class InvalidProfileUpdateException extends RuntimeException {

    public InvalidProfileUpdateException(String message) {
        super(message);
    }
}