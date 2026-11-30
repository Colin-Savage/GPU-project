package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.AccountStatusEnum;

public record ChangeAccountStatusRequest(
    int userId,
    AccountStatusEnum status
) {}