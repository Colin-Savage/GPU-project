package com.neueda.leap.src.repo;

import java.util.List;

import org.apache.ibatis.annotations.*;

import com.neueda.leap.src.DTOs.HoldingResponse;
import org.springframework.transaction.annotation.Transactional;

import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.LogResponse;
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
    // One statement updates holdings, users and order_log; Postgres applies it atomically,
    // and @Transactional rolls everything back if any part fails.
    @Transactional(rollbackFor = Exception.class)
    @ResultMap("com.neueda.leap.src.repo.LogMapper.LogResponseMap")
    @Select("""
        WITH bought AS (
            INSERT INTO holdings (user_id, instrument_id, quantity)
            VALUES (#{order.userId}, #{order.instrumentId}, #{order.quantity})
            ON CONFLICT (user_id, instrument_id)
            DO UPDATE SET quantity = holdings.quantity + EXCLUDED.quantity
            RETURNING user_id, instrument_id, quantity
        ),
        deducted AS (
            UPDATE users
            SET cash = cash - (#{order.quantity} * #{order.price})
            WHERE user_id = #{order.userId}
              AND cash >= (#{order.quantity} * #{order.price})
            RETURNING *
        ),
        logged AS (
            INSERT INTO order_log (user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price)
            VALUES (#{log.userId}, #{log.instrumentId}, #{log.status}, #{log.reason}, #{log.side}, #{log.quantity}, #{log.submittedAt}, #{log.executedAt}, #{log.price})
            RETURNING order_log_id, user_id, instrument_id, status_id, reason, side, quantity,
                  submitted_at, executed_at, price
        )
        SELECT * FROM logged
    """)
    LogResponse buyInstrument(@Param("order") OrderRequest buyRequest, @Param("log") LogEntry log);

    @Transactional(rollbackFor = Exception.class)
    @ResultMap("com.neueda.leap.src.repo.LogMapper.LogResponseMap")
    @Select("""
        WITH updated AS (
            UPDATE holdings
            SET quantity = quantity - #{order.quantity}
            WHERE user_id = #{order.userId}
              AND instrument_id = #{order.instrumentId}
              AND quantity > #{order.quantity}
            RETURNING user_id, instrument_id, quantity
        ),
        deleted AS (
            DELETE FROM holdings
            WHERE user_id = #{order.userId}
              AND instrument_id = #{order.instrumentId}
              AND quantity = #{order.quantity}
            RETURNING user_id, instrument_id, 0 AS quantity
        ),
        added AS (
            UPDATE users
            SET cash = cash + (#{order.quantity} * #{order.price})
            WHERE user_id = #{order.userId}
            RETURNING *
        ),
        logged AS (
            INSERT INTO order_log (user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price)
            VALUES (#{log.userId}, #{log.instrumentId}, #{log.status}, #{log.reason}, #{log.side}, #{log.quantity}, #{log.submittedAt}, #{log.executedAt}, #{log.price})
            RETURNING order_log_id, user_id, instrument_id, status_id, reason, side, quantity,
                  submitted_at, executed_at, price
        )
        SELECT * FROM logged
    """)
    LogResponse sellInstrument(@Param("order") OrderRequest sellRequest, @Param("log") LogEntry log);
}
