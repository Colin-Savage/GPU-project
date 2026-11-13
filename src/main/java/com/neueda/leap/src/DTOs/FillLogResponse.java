package com.neueda.leap.src.DTOs;

import java.sql.Timestamp;

public record FillLogResponse(Long fillLogId, Long cashAccountId, Double amount, String type, Timestamp timestamp) {}
