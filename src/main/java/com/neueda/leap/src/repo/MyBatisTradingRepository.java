package com.neueda.leap.src.repo;

import com.neueda.leap.src.DTOs.ChangeAccountStatusRequest;
import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.OrderReasonEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;

import jakarta.validation.Valid;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestBody;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Repository
@Primary
public class MyBatisTradingRepository implements TradingRepository {
    private final TradingMapper tradingMapper;
    private final InstrumentMapper instrumentMapper;
    private final HoldingsMapper holdingsMapper;
    private final LogMapper logMapper;


    public MyBatisTradingRepository(TradingMapper tradingMapper, InstrumentMapper instrumentMapper, HoldingsMapper holdingsMapper, LogMapper logMapper) {
        this.tradingMapper = tradingMapper;
        this.instrumentMapper = instrumentMapper;
        this.holdingsMapper = holdingsMapper;
        this.logMapper = logMapper;
    }

    @Override
    public List<Customer> customers() { return tradingMapper.getAllCustomers();}

    @Override
    public Customer createCustomer(@Valid @RequestBody CustomerRequest request) {
        return tradingMapper.createCustomer(request);
    }

    @Override
    public Customer getCustomerById(int id){
        return tradingMapper.getCustomerById(id);
    }

    @Override 
    public Customer getCustomerByEmail(String email){
        return tradingMapper.getCustomerByEmail(email);
    }

    @Override
    public Customer resetCustomerPassword(String email, String password){
        return tradingMapper.resetCustomerPassword(email, password);
    }

    @Override
    public Double getLastDayPortfolioValue(int userId){
        return tradingMapper.getLastDayPortfolioValue(userId);
    }

    @Override
    public Double setLastDayPortfolioValue(int userId, Double value){
        return tradingMapper.setLastDayPortfolioValue(userId, value);
    }

    @Override 
    public Customer changeAccountStatus(ChangeAccountStatusRequest change){
        return tradingMapper.changeAccountStatus(change.userId(), change.status());
    }
    @Override
    public List<InstrumentResponse> getAllInstruments(){
        return instrumentMapper.getAllInstruments();
    }

    @Override 
    public List<HoldingResponse> getAllHoldings(){
        return holdingsMapper.getAllHoldings();
    }
    @Override
    public List<HoldingResponse> getHoldingsByUserId(int userId) {
        return holdingsMapper.getHoldingsByUserId(userId);
    }

    @Override
    public InstrumentResponse getInstrumentById(int instrumentId) {
        return instrumentMapper.getInstrumentById(instrumentId);
    }

    @Override
    public InstrumentResponse getInstrumentBySymbol(String symbol) {
        return instrumentMapper.getInstrumentBySymbol(symbol);
    }

    @Override
    public HoldingResponse getHoldingByUserIdAndInstId(int userId, int instrumentId){
        return holdingsMapper.getHoldingByUserIdAndInstId(userId, instrumentId);
    }

    @Override
    public LogResponse buyInstrument(OrderRequest buyRequest, LogEntry log) {
        log.setExecutedAt(Timestamp.from(Instant.now()));
        log.setStatus(OrderStatusEnum.FILLED);
        return holdingsMapper.buyInstrument(buyRequest, log);
    }

    @Override
    public LogResponse sellInstrument(OrderRequest sellRequest, LogEntry log) {
        log.setExecutedAt(Timestamp.from(Instant.now()));
        log.setStatus(OrderStatusEnum.FILLED);
        return holdingsMapper.sellInstrument(sellRequest, log);
    }

    @Override 
    public Customer deductCash(OrderRequest buyRequest){
        return tradingMapper.deductCash(buyRequest.userId(), buyRequest.quantity(), buyRequest.price());
    }

    @Override 
    public Customer addCash(OrderRequest addRequest){
        return tradingMapper.addCash(addRequest.userId(), addRequest.quantity(), addRequest.price());
    }

    @Override 
    public void addMoney(int userId){
        tradingMapper.addMoney(userId);
    }

    @Override
    public LogEntry enterLog(LogEntry log){
        return logMapper.enterLog(log);
    }

    @Override
    public List<LogResponse> getUserHistory(int userId){
        return logMapper.getUserHistory(userId);
    }

    @Override 
    public List<LogResponse> getInstrumentHistory(int instId){
        return logMapper.getInstrumentHistory(instId);
    }

    @Override 
    public List<LogResponse> getAllLogs(){
        return logMapper.getAllLogs();
    }

    @Override
    public List<LogResponse> filterLogs(Integer customerId, OrderSideEnum side, Timestamp start, Timestamp end,
            List<Integer> instrumentIds, boolean ascending) {
        return logMapper.filterLogs(customerId, side, start, end, instrumentIds, ascending);
    }
}