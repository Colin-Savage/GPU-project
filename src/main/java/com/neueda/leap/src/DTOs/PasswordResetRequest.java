package com.neueda.leap.src.DTOs;

import jakarta.validation.constraints.NotBlank;

public record PasswordResetRequest(
    @NotBlank String email,
    @NotBlank String code,
    @NotBlank String password
) {}