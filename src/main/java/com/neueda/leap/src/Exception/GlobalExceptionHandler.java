package com.neueda.leap.src.Exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler extends RuntimeException {

        @ExceptionHandler(IllegalOrderException.class)
        public ResponseEntity<String> handleIllegalOrder(IllegalOrderException ex) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY) // 422
                    .body(ex.getMessage());
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<String> handleValidation(MethodArgumentNotValidException ex) {
            String message = ex.getBindingResult().getFieldErrors().stream()
                    .map(e -> e.getField() + " " + e.getDefaultMessage())
                    .collect(Collectors.joining("; "));
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY) // 422
                    .body(message);
        }

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<String> handleNotFound(ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND) // 404
                    .body(ex.getMessage());
        }

        @ExceptionHandler(EmailConflictException.class)
        public ResponseEntity<String> handleEmailConflict(EmailConflictException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ex.getMessage()); // 409
        }

        @ExceptionHandler(RegistrationException.class)
        public ResponseEntity<String> handleRegistrationException(RegistrationException ex) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
            .body(ex.getMessage()); // 422
        }

        @ExceptionHandler(UnaffordableException.class)
        public ResponseEntity<String> handleUnaffordableException(UnaffordableException ex) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
            .body(ex.getMessage()); // 422
        }

        @ExceptionHandler(FauxnanceException.class)
        public ResponseEntity<String> handleFauxnanceException(FauxnanceException ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(ex.getMessage()); // 503
        }
    }

