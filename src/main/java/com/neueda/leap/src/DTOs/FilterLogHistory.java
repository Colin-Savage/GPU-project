package com.neueda.leap.src.DTOs;

import java.sql.Timestamp;

import com.neueda.leap.src.Enums.AssetClassEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;

import io.micrometer.common.lang.Nullable;

public class FilterLogHistory {

    @Nullable 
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
}
