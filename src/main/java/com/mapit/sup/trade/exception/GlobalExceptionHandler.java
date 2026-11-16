package com.mapit.sup.trade.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.mapit.sup.exception.DataNotFoundException;
import com.mapit.sup.trade.dto.ApiResponse;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---- Helper: generic safe responses ----
    private ResponseEntity<ApiResponse<Object>> badRequest(String msg) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>(false, msg, null));
    }

    private ResponseEntity<ApiResponse<Object>> notFound(String msg) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse<>(false, msg, null));
    }

    private ResponseEntity<ApiResponse<Object>> serverError() {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(false, "Internal server error", null));
    }

    // ---------------------------------------------------------------------
    // 404 - Not Found (do NOT echo exception message to client)
    // ---------------------------------------------------------------------
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleResourceNotFound(ResourceNotFoundException ex) {
        logger.warn("Resource not found: {}", ex.getMessage());
        return notFound("Resource not found");
    }

    @ExceptionHandler(DataNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataNotFound(DataNotFoundException ex) {
        logger.warn("Data not found: {}", ex.getMessage());
        return notFound("Data not found");
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleEntityNotFound(EntityNotFoundException ex) {
        logger.warn("Entity not found: {}", ex.getMessage());
        return notFound("Resource not found");
    }

    // ---------------------------------------------------------------------
    // 400 - Bad Request (do NOT echo exception message to client)
    // ---------------------------------------------------------------------
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadRequestException(BadRequestException ex) {
        // log detailed internal message
        logger.warn("Bad request: {}", ex.getMessage());
        // return generic safe message
        return badRequest("Invalid request parameters");
    }

    // RetryPaymentException messages are application-controlled and safe to show.
    @ExceptionHandler(RetryPaymentException.class)
    public ResponseEntity<ApiResponse<Object>> handleRetryPaymentException(RetryPaymentException ex) {
        logger.warn("Retry payment request rejected: {}", ex.getMessage());
        return badRequest(ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        // ex.getValue() can contain attacker payload -> log, but do not return
        logger.warn("Type mismatch param='{}' value='{}' requiredType='{}'",
                ex.getName(),
                ex.getValue(),
                (ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown"));
        return badRequest("Invalid request parameters");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraintViolation(ConstraintViolationException ex) {
        logger.warn("Constraint violation: {}", ex.getMessage());
        return badRequest("Invalid request parameters");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        logger.warn("Method argument not valid: {}", ex.getMessage());
        return badRequest("Invalid request parameters");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotReadable(HttpMessageNotReadableException ex) {
        logger.warn("Message not readable: {}", ex.getMessage());
        return badRequest("Invalid request body");
    }

    // Catch common parsing errors safely (extra hardening)
    @ExceptionHandler(NumberFormatException.class)
    public ResponseEntity<ApiResponse<Object>> handleNumberFormat(NumberFormatException ex) {
        logger.warn("Number format exception: {}", ex.getMessage());
        return badRequest("Invalid request parameters");
    }

    // ---------------------------------------------------------------------
    // Runtime - keep generic
    // ---------------------------------------------------------------------
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Object>> handleRuntimeException(RuntimeException ex) {
        logger.error("Runtime exception occurred", ex);
        return badRequest("Request could not be processed");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleException(Exception ex) {
        logger.error("Unhandled exception occurred", ex);
        return serverError();
    }
    
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<?> handleNoResourceFound(
            NoResourceFoundException ex,
            HttpServletRequest request) throws NoResourceFoundException {

        String uri = request.getRequestURI();

        // Only handle image paths
        if (uri.contains("/images/")) {
            logger.warn("Image not found: {}", uri);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        // Let other missing resources behave normally
        throw ex;
    }
}





