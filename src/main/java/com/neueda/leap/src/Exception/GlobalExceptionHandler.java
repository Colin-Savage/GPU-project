package com.neueda.leap.src.Exception;


import com.neueda.leap.src.DTOs.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler extends RuntimeException {

        @ExceptionHandler(IllegalOrderException.class)
        public ResponseEntity<ApiErrorResponse> handleIllegalOrder(IllegalOrderException ex) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY) // 422
                    .body(new ApiErrorResponse(422, ex.getMessage()));
        }

        @ExceptionHandler(EmailConflictException.class)
        public ResponseEntity<Void> handleEmailConflict(EmailConflictException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build(); // 409
        }
    }

