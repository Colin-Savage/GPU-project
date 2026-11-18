package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;

import java.time.LocalDateTime;

public record OrderLogResponse(Long orderLogId, Long customerId, Long instrumentId, OrderSideEnum side, Integer quantity, OrderStatusEnum status, LocalDateTime createdAt) {}
