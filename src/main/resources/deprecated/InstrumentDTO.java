package com.neueda.leap.src.DTOs;

import java.math.BigDecimal;
import java.util.Objects;

import com.neueda.leap.src.Enums.AssetClassEnum;

public class InstrumentDTO {
    private BigDecimal price;   // latest indicative quote (BR-13)
    private String ticker;
    private String name;
    private AssetClassEnum assetClass;
    private String currency;    // quote currency, matches CashLedgerDTO currency
    private boolean tradable;   // BR-05

    public InstrumentDTO(String name, String ticker, AssetClassEnum assetClass, String currency) {
        this.name = name;
        this.ticker = Objects.requireNonNull(ticker, "Ticker cannot be null").toUpperCase();
        this.assetClass = Objects.requireNonNull(assetClass, "Asset class cannot be null");
        this.currency = Objects.requireNonNull(currency, "Currency cannot be null").toUpperCase();
        this.price = BigDecimal.ZERO;
        this.tradable = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return ticker.equals(((InstrumentDTO) o).ticker);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ticker);
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Price cannot be null or negative");
        }
        this.price = price;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker.toUpperCase();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AssetClassEnum getAssetClass() {
        return assetClass;
    }

    public String getCurrency() {
        return currency;
    }

    public boolean isTradable() {
        return tradable;
    }

    public void setTradable(boolean tradable) {
        this.tradable = tradable;
    }
}
