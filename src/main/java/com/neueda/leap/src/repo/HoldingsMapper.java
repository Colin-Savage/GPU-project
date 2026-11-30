package com.neueda.leap.src.repo;

import java.util.List;

import org.apache.ibatis.annotations.*;

import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.OrderRequest;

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

    @Select("""
        SELECT * FROM holdings
        """)
    List<HoldingResponse> getAllHoldings();

    @Select("""
        SELECT * FROM holdings WHERE user_id = #{userId} AND instrument_id = #{instrumentId}
        """)
    HoldingResponse getHoldingByUserIdAndInstId(int userId, int instrumentId);

    // adds to the existing holding, or creates it if the user doesn't hold the instrument yet
    @ResultMap("HoldingResponseMap")
    @Select("""
        INSERT INTO holdings (user_id, instrument_id, quantity)
        VALUES (#{userId}, #{instrumentId}, #{quantity})
        ON CONFLICT (user_id, instrument_id)
        DO UPDATE SET quantity = holdings.quantity + EXCLUDED.quantity
        RETURNING user_id, instrument_id, quantity
    """)
    HoldingResponse buyInstrument(OrderRequest buyRequest);

    @ResultMap("HoldingResponseMap")
    @Select("""
        WITH updated AS (
            UPDATE holdings
            SET quantity = quantity - #{quantity}
            WHERE user_id = #{userId}
              AND instrument_id = #{instrumentId}
              AND quantity > #{quantity}
            RETURNING user_id, instrument_id, quantity
        ),
        deleted AS (
            DELETE FROM holdings
            WHERE user_id = #{userId}
              AND instrument_id = #{instrumentId}
              AND quantity = #{quantity}
            RETURNING user_id, instrument_id, 0 AS quantity
        )
        SELECT user_id, instrument_id, quantity FROM updated
        UNION ALL
        SELECT user_id, instrument_id, quantity FROM deleted
    """)
    HoldingResponse sellInstrument(OrderRequest sellRequest);
}
