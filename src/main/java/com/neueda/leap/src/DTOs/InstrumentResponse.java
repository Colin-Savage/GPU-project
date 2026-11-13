package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.AssetClassEnum;

public class InstrumentResponse {
    Long instrumentId;
    String symbol;
    AssetClassEnum assetClass;

    public InstrumentResponse(Long instrumentId, String symbol, AssetClassEnum assetClass) {
        this.instrumentId = instrumentId;
        this.symbol = symbol;
        this.assetClass = assetClass;
    }

    public Long getInstrumentId() {
        return instrumentId;
    }

    public void setInstrumentId(Long instrumentId) {
        this.instrumentId = instrumentId;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public AssetClassEnum getAssetClass() {
        return assetClass;
    }

    public void setAssetClass(AssetClassEnum assetClass) {
        this.assetClass = assetClass;
    }
}
