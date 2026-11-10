package com.neueda.leap.src.DTOs;

import java.time.LocalDateTime;

public record FillLogResponse(Long fillLogId, Long cashAccountId, Double amount, String type, LocalDateTime timestamp) {}
