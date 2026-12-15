package com.neueda.leap.src.analyst_path;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.neueda.leap.src.DTOs.FilterLogHistory;
import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.OrderReasonEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.repo.TradingRepository;

@Service
public class AnalystService {
    private AnalystMapper mapper;
    private TradingRepository repository;
    private final JdbcTemplate primaryJdbc;
    private final TransactionTemplate primaryReadTx;
    private final String users = "users";
    private final String instruments = "instruments";
    private final String holdings = "holdings";
    private final String order_log = "order_log";

    // Unqualified JdbcTemplate / PlatformTransactionManager resolve to the @Primary (goldenGooseDb) beans
    public AnalystService(AnalystMapper mapper, TradingRepository repository,
                          JdbcTemplate primaryJdbc, PlatformTransactionManager primaryTxManager) {
        this.mapper = mapper;
        this.repository = repository;
        this.primaryJdbc = primaryJdbc;
        this.primaryReadTx = new TransactionTemplate(primaryTxManager);
        // One consistent snapshot across all four tables, so foreign keys line up
        this.primaryReadTx.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
        this.primaryReadTx.setReadOnly(true);
    }

    /** Replaces everything in goldenGooseAnalystDb with the current contents of goldenGooseDb. */
    @Transactional("analystTxManager")
    public ResponseEntity<Map<String, Integer>> updateDatabase() {
        Map<String, List<Map<String, Object>>> snapshot = primaryReadTx.execute(status -> Map.of(
                users, primaryJdbc.queryForList("SELECT * FROM users"),
                instruments, primaryJdbc.queryForList("SELECT * FROM instruments"),
                holdings, primaryJdbc.queryForList("SELECT * FROM holdings"),
                order_log, primaryJdbc.queryForList("SELECT * FROM order_log")));

        mapper.clearAllTables();

        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put(users, insertInChunks(snapshot.get(users), mapper::insertUsers));
        counts.put(instruments, insertInChunks(snapshot.get(instruments), mapper::insertInstruments));
        counts.put(holdings, insertInChunks(snapshot.get(holdings), mapper::insertHoldings));
        counts.put(order_log, insertInChunks(snapshot.get(order_log), mapper::insertOrderLogs));

        mapper.resetUserSequence();
        mapper.resetInstrumentSequence();
        mapper.resetOrderLogSequence();
        return new ResponseEntity<>(counts, HttpStatus.OK);
    }

    // Chunked to stay under PostgreSQL's 32767 bind-parameter limit per statement
    private int insertInChunks(List<Map<String, Object>> rows, ToIntFunction<List<Map<String, Object>>> insert) {
        int total = 0;
        for (int i = 0; i < rows.size(); i += 500) {
            total += insert.applyAsInt(rows.subList(i, Math.min(i + 500, rows.size())));
        }
        return total;
    }

    public ResponseEntity<List<LogResponse>> getAllLogs(){
        return new ResponseEntity<>(mapper.getAllLogs(), HttpStatus.OK);
    }

    public List<Customer> getAllCustomers() {
        return mapper.getAllCustomers();
    }

    public List<InstrumentResponse> getAllInstruments() {
        return mapper.getAllInstruments();
    }

    public List<HoldingResponse> getHoldingsByUserId(int userId) {
        return mapper.getHoldingsByUserId(userId);
    }

    public ResponseEntity<List<LogResponse>> filterLogs(FilterLogHistory filter){
        // null = no instrument restriction; an empty list = nothing can match
        List<Integer> instrumentIds = null;

        if (filter.getTicker() != null) {
            InstrumentResponse instrument = repository.getInstrumentBySymbol(filter.getTicker());
            if (instrument == null) {
                return new ResponseEntity<>(List.of(), HttpStatus.OK);
            }
            instrumentIds = List.of(instrument.getInstrumentId());
        }

        if (filter.getAssetClass() != null) {
            List<Integer> classIds = repository.getAllInstruments().stream()
                    .filter(i -> i.getAssetClass() == filter.getAssetClass())
                    .map(InstrumentResponse::getInstrumentId)
                    .toList();
            if (instrumentIds == null) {
                instrumentIds = classIds;
            } else {
                instrumentIds = instrumentIds.stream().filter(classIds::contains).toList();
            }
            if (instrumentIds.isEmpty()) {
                return new ResponseEntity<>(List.of(), HttpStatus.OK);
            }
        }

        boolean ascending = Boolean.TRUE.equals(filter.getAscending());

        return new ResponseEntity<>(mapper.filterLogs(filter.getCustomerId(), filter.getSide(),
                filter.getStart(), filter.getEnd(), instrumentIds, ascending), HttpStatus.OK);
    }
}