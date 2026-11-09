package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.AccountStatusEnum;

import java.time.LocalDateTime;

public record CustomerResponse(Long customerId, String email, LocalDateTime createdAt, AccountStatusEnum accountStatus) {}
