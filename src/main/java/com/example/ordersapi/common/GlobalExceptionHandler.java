package com.example.ordersapi.common;

import com.example.ordersapi.common.dto.ApiErrorResponse;
import com.example.ordersapi.common.dto.FieldErrorResponse;
import com.example.ordersapi.common.dto.ValidationErrorResponse;
import com.example.ordersapi.orders.exception.OrderNotFoundException;
import com.example.ordersapi.customers.exception.CustomerNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import com.example.ordersapi.auth.exception.EmailAlreadyTakenException;
import com.example.ordersapi.auth.exception.InvalidCredentialsException;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler({
                        OrderNotFoundException.class,
                        CustomerNotFoundException.class
        })
        public ResponseEntity<ApiErrorResponse> handleResourceNotFound(
                        RuntimeException exception,
                        HttpServletRequest request) {
                ApiErrorResponse response = new ApiErrorResponse(
                                HttpStatus.NOT_FOUND.value(),
                                HttpStatus.NOT_FOUND.getReasonPhrase(),
                                exception.getMessage(),
                                request.getRequestURI(),
                                LocalDateTime.now());

                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ValidationErrorResponse> handleValidationError(
                        MethodArgumentNotValidException exception,
                        HttpServletRequest request) {
                List<FieldErrorResponse> errors = exception.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .map(error -> new FieldErrorResponse(
                                                error.getField(),
                                                error.getDefaultMessage()))
                                .toList();

                ValidationErrorResponse response = new ValidationErrorResponse(
                                HttpStatus.BAD_REQUEST.value(),
                                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                "Validation failed",
                                request.getRequestURI(),
                                errors,
                                LocalDateTime.now());

                return ResponseEntity.badRequest().body(response);
        }

        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ApiErrorResponse> handleInvalidRequestBody(
                        HttpMessageNotReadableException exception,
                        HttpServletRequest request) {
                ApiErrorResponse response = new ApiErrorResponse(
                                HttpStatus.BAD_REQUEST.value(),
                                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                "Invalid request body",
                                request.getRequestURI(),
                                LocalDateTime.now());

                return ResponseEntity.badRequest().body(response);
        }

        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<ApiErrorResponse> handleTypeMismatch(
                        MethodArgumentTypeMismatchException exception,
                        HttpServletRequest request) {
                ApiErrorResponse response = new ApiErrorResponse(
                                HttpStatus.BAD_REQUEST.value(),
                                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                "Invalid value for parameter: " + exception.getName(),
                                request.getRequestURI(),
                                LocalDateTime.now());

                return ResponseEntity.badRequest().body(response);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiErrorResponse> handleUnexpectedError(
                        Exception exception,
                        HttpServletRequest request) {
                ApiErrorResponse response = new ApiErrorResponse(
                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                                "An unexpected error occurred",
                                request.getRequestURI(),
                                LocalDateTime.now());

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

        @ExceptionHandler(EmailAlreadyTakenException.class)
        public ResponseEntity<ApiErrorResponse> handleEmailAlreadyTaken(
                        EmailAlreadyTakenException exception,
                        HttpServletRequest request) {
                ApiErrorResponse response = new ApiErrorResponse(
                                HttpStatus.CONFLICT.value(),
                                HttpStatus.CONFLICT.getReasonPhrase(),
                                exception.getMessage(),
                                request.getRequestURI(),
                                LocalDateTime.now());

                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        @ExceptionHandler(InvalidCredentialsException.class)
        public ResponseEntity<ApiErrorResponse> handleInvalidCredentials(
                        InvalidCredentialsException exception,
                        HttpServletRequest request) {
                ApiErrorResponse response = new ApiErrorResponse(
                                HttpStatus.UNAUTHORIZED.value(),
                                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                                exception.getMessage(),
                                request.getRequestURI(),
                                LocalDateTime.now());

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
}