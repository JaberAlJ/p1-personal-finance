package com.example.finance.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ProblemDetail handleDuplicateEmail(
            EmailAlreadyRegisteredException exception
    ) {
        return problem(
                HttpStatus.CONFLICT,
                "Email already registered",
                exception.getMessage()
        );
    }

    @ExceptionHandler(InvalidCurrencyException.class)
    public ProblemDetail handleInvalidCurrency(
            InvalidCurrencyException exception
    ) {
        return problem(
                HttpStatus.BAD_REQUEST,
                "Invalid currency",
                exception.getMessage()
        );
    }

    @ExceptionHandler(InvalidProfileUpdateException.class)
    public ProblemDetail handleInvalidProfileUpdate(
            InvalidProfileUpdateException exception
    ) {
        return problem(
                HttpStatus.BAD_REQUEST,
                "Invalid profile update",
                exception.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(
            MethodArgumentNotValidException exception
    ) {
        String detail = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": "
                        + error.getDefaultMessage())
                .distinct()
                .collect(Collectors.joining("; "));

        return problem(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                detail
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(
            IllegalArgumentException exception
    ) {
        return problem(
                HttpStatus.BAD_REQUEST,
                "Invalid request",
                exception.getMessage()
        );
    }

    private ProblemDetail problem(
            HttpStatus status,
            String title,
            String detail
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                status, detail
        );

        problem.setTitle(title);
        problem.setType(URI.create(
                "https://api.example.com/problems/"
                        + status.value()
        ));

        return problem;
    }
}