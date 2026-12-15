package com.neueda.leap.src.analyst_path;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.*;

import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.OrderSideEnum;

@Mapper
public interface AnalystMapper {

    @Results(id = "AnalystCustomerMap", value = {
            @Result(property = "clientId", column = "user_id", id = true),
            @Result(property = "firstName", column = "first_name"),
            @Result(property = "lastName", column = "last_name"),
            @Result(property = "email", column = "email"),
            @Result(property = "password", column = "user_password"),
            @Result(property = "role", column = "user_role"),
            @Result(property = "cash", column = "cash"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "accountStatus", column = "user_status"),
    })
    // Column order must match Customer's all-args constructor, which MyBatis uses for auto-mapping
    @Select("SELECT user_id, first_name, last_name, email, user_password, user_role, cash, created_at, user_status FROM users WHERE user_role = 'CUSTOMER'")
    List<Customer> getAllCustomers();

    @Results(id = "AnalystInstrumentMap", value = {
            @Result(property = "instrumentId", column = "instrument_id", id = true),
            @Result(property = "symbol", column = "symbol"),
            @Result(property = "instrumentName", column = "instrument_name"),
            @Result(property = "exchange", column = "exchange"),
            @Result(property = "currency", column = "currency"),
            @Result(property = "assetClass", column = "asset_class"),
    })
    @Select("SELECT instrument_id, symbol, instrument_name, asset_class, exchange, currency FROM instruments")
    List<InstrumentResponse> getAllInstruments();

    @Results(id = "AnalystHoldingMap", value = {
            @Result(property = "userId", column = "user_id", id = true),
            @Result(property = "instrumentId", column = "instrument_id", id = true),
            @Result(property = "quantity", column = "quantity"),
    })
    @Select("SELECT user_id, instrument_id, quantity FROM holdings WHERE user_id = #{userId}")
    List<HoldingResponse> getHoldingsByUserId(int userId);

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

    // @Results builds its map for the method's return type, so it must sit on a LogResponse method
    @Results(id = "LogMap", value = {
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
    @ResultMap("LogMap")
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

    // ---------- Sync from the primary database (rows are column-name keyed maps) ----------

    @Update("TRUNCATE TABLE holdings, order_log, users, instruments")
    void clearAllTables();

    @Insert("""
        <script>
        INSERT INTO users (user_id, first_name, last_name, email, user_password, user_role, cash, created_at, user_status)
        VALUES
        <foreach item="r" collection="rows" separator=",">
            (#{r.user_id,jdbcType=INTEGER}, #{r.first_name,jdbcType=VARCHAR}, #{r.last_name,jdbcType=VARCHAR},
             #{r.email,jdbcType=VARCHAR}, #{r.user_password,jdbcType=VARCHAR}, #{r.user_role,jdbcType=VARCHAR},
             #{r.cash,jdbcType=NUMERIC}, #{r.created_at,jdbcType=TIMESTAMP}, #{r.user_status,jdbcType=VARCHAR})
        </foreach>
        </script>
        """)
    int insertUsers(@Param("rows") List<Map<String, Object>> rows);

    @Insert("""
        <script>
        INSERT INTO instruments (instrument_id, symbol, instrument_name, asset_class, exchange, currency, tradable)
        VALUES
        <foreach item="r" collection="rows" separator=",">
            (#{r.instrument_id,jdbcType=INTEGER}, #{r.symbol,jdbcType=VARCHAR}, #{r.instrument_name,jdbcType=VARCHAR},
             #{r.asset_class,jdbcType=VARCHAR}, #{r.exchange,jdbcType=VARCHAR}, #{r.currency,jdbcType=CHAR},
             #{r.tradable,jdbcType=BOOLEAN})
        </foreach>
        </script>
        """)
    int insertInstruments(@Param("rows") List<Map<String, Object>> rows);

    @Insert("""
        <script>
        INSERT INTO holdings (user_id, instrument_id, quantity)
        VALUES
        <foreach item="r" collection="rows" separator=",">
            (#{r.user_id,jdbcType=INTEGER}, #{r.instrument_id,jdbcType=INTEGER}, #{r.quantity,jdbcType=INTEGER})
        </foreach>
        </script>
        """)
    int insertHoldings(@Param("rows") List<Map<String, Object>> rows);

    @Insert("""
        <script>
        INSERT INTO order_log (order_log_id, user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price)
        VALUES
        <foreach item="r" collection="rows" separator=",">
            (#{r.order_log_id,jdbcType=INTEGER}, #{r.user_id,jdbcType=INTEGER}, #{r.instrument_id,jdbcType=INTEGER},
             #{r.status_id,jdbcType=VARCHAR}, #{r.reason,jdbcType=VARCHAR}, #{r.side,jdbcType=VARCHAR},
             #{r.quantity,jdbcType=INTEGER}, #{r.submitted_at,jdbcType=TIMESTAMP}, #{r.executed_at,jdbcType=TIMESTAMP},
             #{r.price,jdbcType=NUMERIC})
        </foreach>
        </script>
        """)
    int insertOrderLogs(@Param("rows") List<Map<String, Object>> rows);

    // Explicit ids were copied, so the SERIAL sequences must be moved past them
    @Select("""
        SELECT setval(pg_get_serial_sequence('users', 'user_id'), COALESCE(MAX(user_id), 1), MAX(user_id) IS NOT NULL) FROM users
        """)
    long resetUserSequence();

    @Select("""
        SELECT setval(pg_get_serial_sequence('instruments', 'instrument_id'), COALESCE(MAX(instrument_id), 1), MAX(instrument_id) IS NOT NULL) FROM instruments
        """)
    long resetInstrumentSequence();

    @Select("""
        SELECT setval(pg_get_serial_sequence('order_log', 'order_log_id'), COALESCE(MAX(order_log_id), 1), MAX(order_log_id) IS NOT NULL) FROM order_log
        """)
    long resetOrderLogSequence();
}
