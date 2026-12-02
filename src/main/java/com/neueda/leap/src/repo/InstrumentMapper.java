package com.neueda.leap.src.repo;

import java.util.List;

import org.apache.ibatis.annotations.*;

import com.neueda.leap.src.DTOs.InstrumentResponse;


@Mapper 
public interface InstrumentMapper {

    @Results(id = "InstrumentResponseMap", value = {
        @Result(property = "instrumentId", column = "instrument_id", id = true),
        // @Result(property = "currencyId", column = "currency", id = true),
        @Result(property = "symbol", column = "symbol", id = true),
        @Result(property = "instrumentName", column = "instrument_name"),
        @Result(property = "exchange", column = "exchange"),
        @Result(property = "currency", column = "currency"),
        @Result(property = "assetClass", column = "asset_class", id = true),
    })

    @Select("SELECT instrument_id, symbol, instrument_name, asset_class, exchange, currency FROM instruments")
    List<InstrumentResponse> getAllInstruments();

    @ResultMap("InstrumentResponseMap")
    @Select("SELECT instrument_id, symbol, instrument_name, asset_class, exchange, currency FROM instruments WHERE instrument_id = #{instrumentId}")
    InstrumentResponse getInstrumentById(int instrumentId);

    @ResultMap("InstrumentResponseMap")
    @Select("SELECT instrument_id, symbol, instrument_name, asset_class, exchange, currency FROM instruments WHERE symbol = #{symbol}")
    InstrumentResponse getInstrumentBySymbol(String symbol);
}
