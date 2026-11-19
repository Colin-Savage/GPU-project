package com.neueda.leap.src.Exception;


import com.neueda.leap.src.DTOs.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler extends RuntimeException {

        @ExceptionHandler(IllegalOrderException.class)
        public ResponseEntity<ApiErrorResponse> handleIllegalOrder(IllegalOrderException ex) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY) // 422
                    .body(new ApiErrorResponse(422, ex.getMessage()));
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
            String message = ex.getBindingResult().getFieldErrors().stream()
                    .map(e -> e.getField() + " " + e.getDefaultMessage())
                    .collect(Collectors.joining("; "));
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY) // 422
                    .body(new ApiErrorResponse(422, message));
        }

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND) // 404
                    .body(new ApiErrorResponse(404, ex.getMessage()));
        }

        @ExceptionHandler(EmailConflictException.class)
        public ResponseEntity<Void> handleEmailConflict(EmailConflictException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build(); // 409
        }

        @ExceptionHandler(RegistrationException.class)
        public ResponseEntity<Void> handleRegistrationException(RegistrationException ex) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build(); // 422
        }

        @ExceptionHandler(UnaffordableException.class)
        public ResponseEntity<Void> handleUnaffordableException(UnaffordableException ex) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build(); // 422
        }
    }

