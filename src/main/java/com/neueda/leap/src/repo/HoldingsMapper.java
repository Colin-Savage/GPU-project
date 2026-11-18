package com.neueda.leap.src.repo;

import java.util.List;

import org.apache.ibatis.annotations.*;

import com.neueda.leap.src.DTOs.HoldingResponse;

@Mapper
public interface HoldingsMapper {

    @Results(id = "HoldingResponseMap", value = {
        @Result(property = "userId", column = "user_id", id = true),
        @Result(property = "instrumentId", column = "instrument_id", id = true),
        @Result(property = "quantity", column = "quantity"),
    })
    @Select("""
        SELECT user_id, instrument_id, quantity FROM holdings WHERE user_id = #{userId}
    """)
    List<HoldingResponse> getHoldingsByUserId(int userId);

    // adds to the existing holding, or creates it if the user doesn't hold the instrument yet
    @ResultMap("HoldingResponseMap")
    @Select("""
        INSERT INTO holdings (user_id, instrument_id, quantity)
        VALUES (#{userId}, #{instrumentId}, #{quantity})
        ON CONFLICT (user_id, instrument_id)
        DO UPDATE SET quantity = holdings.quantity + EXCLUDED.quantity
        RETURNING user_id, instrument_id, quantity
    """)
    HoldingResponse buyInstrument(@Param("userId") int userId,
                                  @Param("instrumentId") int instrumentId,
                                  @Param("quantity") int quantity);
}
