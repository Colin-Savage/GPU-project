package com.neueda.leap.src.Controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.DTOs.PasswordResetCodeRequest;
import com.neueda.leap.src.DTOs.PasswordResetRequest;
import com.neueda.leap.src.Service.PasswordResetService;

import jakarta.validation.Valid;

@RestController
public class PasswordResetController {
    private static final Logger logger = LoggerFactory.getLogger(PasswordResetController.class);
    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/auth/password-reset/request")
    public ResponseEntity<MessageResponse> requestCode(@Valid @RequestBody PasswordResetCodeRequest request) {
        try {
            passwordResetService.requestCode(request.email());
            return ResponseEntity.accepted().body(new MessageResponse(
                    "If an account exists for that email, a reset code has been sent."));
        } catch (IllegalStateException exception) {
            logger.warn("Password reset request failed: {}", exception.getMessage(), exception);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new MessageResponse(
                    "Password reset email is temporarily unavailable. Please try again later."));
        }
    }

    @PostMapping("/auth/password-reset/confirm")
    public ResponseEntity<MessageResponse> confirmReset(@Valid @RequestBody PasswordResetRequest request) {
        if (request.password().length() < 8) {
            return ResponseEntity.badRequest().body(new MessageResponse("Password must be at least 8 characters."));
        }
        if (!passwordResetService.confirmCode(request.email(), request.code(), request.password())) {
            return ResponseEntity.badRequest().body(new MessageResponse("The code is invalid or expired. Request a new code and try again."));
        }
        return ResponseEntity.ok(new MessageResponse("Password reset successfully. You can now log in."));
    }

    public record MessageResponse(String message) {}
}
