package com.neueda.leap.src.repo;

import java.util.List;

import org.apache.ibatis.annotations.*;

import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.oldInstrumentResponse;
import com.neueda.leap.src.Domain.Instrument;


@Mapper 
public interface InstrumentMapper {

    @Results(id = "InstrumentResponseMap", value = {
        @Result(property = "instrumentId", column = "instrument_id", id = true),
        // @Result(property = "currencyId", column = "currency", id = true),
        @Result(property = "symbol", column = "symbol", id = true),
        @Result(property = "assetClass", column = "asset_class", id = true),
    })

    @Select("SELECT * FROM instruments")
    List<InstrumentResponse> getAllInstruments();

    @ResultMap("InstrumentResponseMap")
    @Select("SELECT * FROM instruments WHERE instrument_id = #{instrumentId}")
    InstrumentResponse getInstrumentById(int instrumentId);
}
