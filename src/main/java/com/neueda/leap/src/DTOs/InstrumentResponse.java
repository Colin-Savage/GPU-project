package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.AssetClassEnum;

public class InstrumentResponse {
    int instrumentId;
    String symbol;
    AssetClassEnum assetClass;

    public InstrumentResponse(int instrumentId, String symbol, AssetClassEnum assetClass) {
        this.instrumentId = instrumentId;
        this.symbol = symbol;
        this.assetClass = assetClass;
    }

    public int getInstrumentId() {
        return instrumentId;
    }

    public void setInstrumentId(int instrumentId) {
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
