package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.RoleEnum;

import java.sql.Timestamp;

public record CustomerResponse(Long customerId, String firstName, String lastName, String email, RoleEnum role, Double cash, Timestamp createdAt, AccountStatusEnum accountStatus) {}
