package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.AssetClassEnum;

public class InstrumentResponse {
    int instrumentId;
    String symbol;
    String instrumentName;
    String exchange;
    String currency;
    AssetClassEnum assetClass;

    public InstrumentResponse() {
    }

    public InstrumentResponse(int instrumentId, String symbol, AssetClassEnum assetClass) {
        this.instrumentId = instrumentId;
        this.symbol = symbol;
        this.assetClass = assetClass;
    }

    public String getInstrumentName() {
        return instrumentName;
    }

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setInstrumentName(String instrumentName) {
        this.instrumentName = instrumentName;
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
