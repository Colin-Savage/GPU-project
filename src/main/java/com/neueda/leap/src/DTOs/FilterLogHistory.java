package com.neueda.leap.src.DTOs;

import java.sql.Timestamp;
import java.util.List;

import com.neueda.leap.src.Enums.AssetClassEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;

public class FilterLogHistory {

    String ticker;
    OrderSideEnum side;
    AssetClassEnum assetClass;
    Integer customerId;
    Timestamp start;
    Timestamp end;
    Boolean ascending;

    public FilterLogHistory(String ticker, OrderSideEnum side, AssetClassEnum assetClass, Integer customerId, Timestamp start, Timestamp end, Boolean ascending){

        this.ticker = ticker;
        this.side = side;
        this.assetClass = assetClass;
        this.customerId = customerId;
        this.start = start;
        this.end = end;
        this.ascending = ascending;
    }

    public String getTicker() { return ticker; }
    public OrderSideEnum getSide() { return side; }
    public AssetClassEnum getAssetClass() { return assetClass; }
    public Integer getCustomerId() { return customerId; }
    public Timestamp getStart() { return start; }
    public Timestamp getEnd() { return end; }
    public Boolean getAscending() { return ascending; }
}
