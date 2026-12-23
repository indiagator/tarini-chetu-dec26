package com.tarini.shared;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.stream.Collectors;

/** One error shape for the whole product (docs/shared-data-model.md, section 6). */
@RestControllerAdvice
class ErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);

    record ErrorResponse(String error, String message, Instant timestamp) {}

    @ExceptionHandler
    ResponseEntity<ErrorResponse> handle(ApiException e) {
        return answer(e.status(), e.error(), e.getMessage());
    }

    @ExceptionHandler
    ResponseEntity<ErrorResponse> handle(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage()).sorted().collect(Collectors.joining("; "));
        return answer(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
    }

    @ExceptionHandler
    ResponseEntity<ErrorResponse> handle(HttpMessageNotReadableException e) {
        return answer(HttpStatus.BAD_REQUEST, "BAD_BODY", "The request body could not be read");
    }

    /** Everything else: an unknown address, a badly formed id, or a fault of ours (logged, and never shown to the user). */
    @ExceptionHandler
    ResponseEntity<ErrorResponse> handle(Exception e) {
        if (e instanceof MethodArgumentTypeMismatchException m) {
            return answer(HttpStatus.BAD_REQUEST, "BAD_VALUE", "'" + m.getName() + "' has a value we cannot read");
        }
        if (e instanceof org.springframework.web.ErrorResponse known) {
            HttpStatus status = HttpStatus.valueOf(known.getStatusCode().value());
            return answer(status, status.name(), status.getReasonPhrase());
        }
        log.error("Unhandled exception", e);
        return answer(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Something went wrong on our side");
    }

    private static ResponseEntity<ErrorResponse> answer(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(error, message, Instant.now()));
    }
}
