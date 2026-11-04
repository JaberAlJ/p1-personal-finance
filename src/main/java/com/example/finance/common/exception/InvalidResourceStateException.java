package com.example.finance.common.exception;

public class InvalidResourceStateException extends RuntimeException {

    public InvalidResourceStateException(String message) {
        super(message);
    }
}