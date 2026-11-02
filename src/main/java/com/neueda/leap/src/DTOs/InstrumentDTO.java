package com.neueda.leap.src.DTOs;

public class InstrumentDTO {
    private double price;
    private String ticker;
    private String name;

    public InstrumentDTO(String name, String ticker){
        this.name=name;
        this.ticker=ticker.toUpperCase();
        this.price = 0.0;

    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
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
}
