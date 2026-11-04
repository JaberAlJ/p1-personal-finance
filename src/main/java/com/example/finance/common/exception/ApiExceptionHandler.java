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

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(
            ResourceNotFoundException exception
    ) {
        return problem(
                HttpStatus.NOT_FOUND,
                "Resource not found",
                exception.getMessage()
        );
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ProblemDetail handleDuplicateResource(
            DuplicateResourceException exception
    ) {
        return problem(
                HttpStatus.CONFLICT,
                "Duplicate resource",
                exception.getMessage()
        );
    }

    @ExceptionHandler(InvalidResourceStateException.class)
    public ProblemDetail handleInvalidResourceState(
            InvalidResourceStateException exception
    ) {
        return problem(
                HttpStatus.CONFLICT,
                "Invalid resource state",
                exception.getMessage()
        );
    }

    @ExceptionHandler(
            org.springframework.http.converter.HttpMessageNotReadableException.class
    )
    public ProblemDetail handleUnreadableRequest(
            org.springframework.http.converter.HttpMessageNotReadableException exception
    ) {
        return problem(
                HttpStatus.BAD_REQUEST,
                "Invalid request body",
                "The request contains malformed JSON or an invalid field value."
        );
    }

    @ExceptionHandler(
            org.springframework.dao.DataIntegrityViolationException.class
    )
    public ProblemDetail handleDataIntegrityViolation(
            org.springframework.dao.DataIntegrityViolationException exception
    ) {
        return problem(
                HttpStatus.CONFLICT,
                "Data integrity conflict",
                "The requested operation conflicts with an existing database constraint."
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