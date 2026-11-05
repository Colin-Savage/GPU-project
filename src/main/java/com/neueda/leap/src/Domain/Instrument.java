package com.neueda.leap.src.Domain;

public  class Instrument {
    private final String ticker;

    protected Instrument(String ticker, double feeRate) {
        this.ticker = ticker;
    }

    public String getTicker() {
        return ticker;
    }

    
    public  double calculateFee(double tradeValue, double feeRate){
        return tradeValue*feeRate;
    }

    
}


