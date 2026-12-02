package com.neueda.leap.src.repo;

import java.util.List;

import org.apache.ibatis.annotations.*;

import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.DTOs.OrderRequest;

@Mapper
public interface LogMapper {

    // @Results(id = "LogMap", value = {
    //     @Result(property = "orderLogId", column = "order_log_id", id = true),
    //     @Result(property = "userId", column = "user_id", id = true),
    //     @Result(property = "instrumentId", column = "instrument_id", id = true),
    //     @Result(property = "status", column = "status_id", id = true),
    //     @Result(property = "reason", column = "reason", id = true),
    //     @Result(property = "side", column = "side", id = true),
    //     @Result(property = "quantity", column = "quantity", id = true),
    //     @Result(property = "submittedAt", column = "submitted_at", id = true),
    //     @Result(property = "executedAt", column = "executed_at"),
    //     @Result(property = "price", column = "price"),
    // })
    // @ResultMap("LogMap")
    @Select("""
        INSERT INTO order_log (user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price)
        VALUES (#{userId}, #{instrumentId}, #{status}, #{reason}, #{side}, #{quantity}, #{submittedAt}, #{executedAt}, #{price})
        RETURNING user_id AS "userId",
              instrument_id AS "instrumentId",
              status_id AS "status",
              reason,
              side,
              quantity,
              submitted_at AS "submittedAt",
              executed_at AS "executedAt",
              price
        """)
    LogEntry enterLog(LogEntry log);

    @Results(id = "LogResponseMap", value = {
            @Result(property = "orderLogId", column = "order_log_id", id = true),
            @Result(property = "userId", column = "user_id", id = true),
            @Result(property = "instrumentId", column = "instrument_id", id = true),
            @Result(property = "status", column = "status_id"),
            @Result(property = "reason", column = "reason"),
            @Result(property = "side", column = "side"),
            @Result(property = "quantity", column = "quantity"),
            @Result(property = "submittedAt", column = "submitted_at"),
            @Result(property = "executedAt", column = "executed_at"),
            @Result(property = "price", column = "price"),
    })

    @Select("SELECT * FROM order_log WHERE user_id = #{userId}")
    List<LogResponse> getUserHistory(int userId);

    @Select("SELECT * FROM order_log WHERE instrument_id = #{instId}")
    public List<LogResponse> getInstrumentHistory(int instId);

    @Select("SELECT * FROM order_log")
    List<LogResponse> getAllLogs();
}
