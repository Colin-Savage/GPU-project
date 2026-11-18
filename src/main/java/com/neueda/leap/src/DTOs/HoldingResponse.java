package com.neueda.leap.src.DTOs;

public class HoldingResponse {
    Long userId;
    Long instrumentId;
    Integer quantity;

    public HoldingResponse(Long userId, Long instrumentId, Integer quantity) {
        this.userId = userId;
        this.instrumentId = instrumentId;
        this.quantity = quantity;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getInstrumentId() {
        return instrumentId;
    }

    public void setInstrumentId(Long instrumentId) {
        this.instrumentId = instrumentId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
