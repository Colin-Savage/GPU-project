package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.OrderSideEnum;

public record OrderLogRequest(Long instrumentId, OrderSideEnum side, Integer quantity) {}
