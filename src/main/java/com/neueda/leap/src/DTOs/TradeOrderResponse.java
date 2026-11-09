package com.neueda.leap.src.DTOs;

import java.time.LocalDateTime;

public record TradeOrderResponse(Long tradeOrderId, Long orderLogId, Double executionPrice, Integer executedQuantity, LocalDateTime executedAt) {}
