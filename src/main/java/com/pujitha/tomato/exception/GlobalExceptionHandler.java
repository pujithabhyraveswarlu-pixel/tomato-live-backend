package com.pujitha.tomato.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Validation Errors - 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .get(0)
                .getDefaultMessage();

        return createErrorResponse(
                400,
                "Bad Request",
                message,
                HttpStatus.BAD_REQUEST
        );
    }

    // Invalid Order Status - 400
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidStatus(
            IllegalStateException exception) {

        return createErrorResponse(
                400,
                "Bad Request",
                exception.getMessage(),
                HttpStatus.BAD_REQUEST
        );
    }

    // Missing Idempotency Key - 400
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException exception) {

        return createErrorResponse(
                400,
                "Bad Request",
                exception.getMessage(),
                HttpStatus.BAD_REQUEST
        );
    }

    // Order Not Found - 404
    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleOrderNotFound(
            OrderNotFoundException exception) {

        return createErrorResponse(
                404,
                "Not Found",
                exception.getMessage(),
                HttpStatus.NOT_FOUND
        );
    }

    // Common Error Response
    private ResponseEntity<Map<String, Object>> createErrorResponse(
            int status,
            String error,
            String message,
            HttpStatus httpStatus) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", status);
        response.put("error", error);
        response.put("message", message);

        return new ResponseEntity<>(response, httpStatus);
    }
}