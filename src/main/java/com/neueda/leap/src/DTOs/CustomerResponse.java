package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.AccountStatusEnum;

import java.sql.Timestamp;

public record CustomerResponse(Long customerId, String email, String password, Timestamp createdAt, AccountStatusEnum accountStatus) {}
