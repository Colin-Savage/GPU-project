package com.neueda.leap.src.repo;

import java.sql.Timestamp;
import java.util.List;

import org.apache.ibatis.annotations.*;

import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.OrderSideEnum;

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

    @Select("SELECT * FROM order_log WHERE user_id = #{userId} ORDER BY order_log_id DESC")
    List<LogResponse> getUserHistory(int userId);

    @Select("SELECT * FROM order_log WHERE instrument_id = #{instId}")
    public List<LogResponse> getInstrumentHistory(int instId);

    @Select("SELECT * FROM order_log")
    List<LogResponse> getAllLogs();

    // null parameters are ignored; instrumentIds must be null (no filter) or non-empty
    @ResultMap("LogResponseMap")
    @Select("""
        <script>
        SELECT * FROM order_log
        <where>
            <if test="customerId != null">AND user_id = #{customerId}</if>
            <if test="side != null">AND side = #{side}</if>
            <if test="start != null">AND executed_at &gt;= #{start}</if>
            <if test="end != null">AND executed_at &lt;= #{end}</if>
            <if test="instrumentIds != null">
                AND instrument_id IN
                <foreach item="id" collection="instrumentIds" open="(" separator="," close=")">#{id}</foreach>
            </if>
        </where>
        ORDER BY order_log_id <if test="ascending">ASC</if><if test="!ascending">DESC</if>
        </script>
        """)
    List<LogResponse> filterLogs(@Param("customerId") Integer customerId,
                                 @Param("side") OrderSideEnum side,
                                 @Param("start") Timestamp start,
                                 @Param("end") Timestamp end,
                                 @Param("instrumentIds") List<Integer> instrumentIds,
                                 @Param("ascending") boolean ascending);
}
