package com.neueda.leap.src.DTOs;

public class HoldingResponse {
    Long userId;
    int instrumentId;
    Integer quantity;

    public HoldingResponse(Long userId, int instrumentId, Integer quantity) {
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

    public int getInstrumentId() {
        return instrumentId;
    }

    public void setInstrumentId(int instrumentId) {
        this.instrumentId = instrumentId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
