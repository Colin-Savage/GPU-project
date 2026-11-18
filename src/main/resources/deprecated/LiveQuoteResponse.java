package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.MarketStateEnum;

import java.time.LocalDateTime;

public record LiveQuoteResponse(Long quoteId, Long instrumentId, Double price, Boolean isStale, MarketStateEnum marketState, LocalDateTime quotedAt) {}
