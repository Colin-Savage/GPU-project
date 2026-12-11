package com.neueda.leap.src.repo;

import com.neueda.leap.src.DTOs.ChangeAccountStatusRequest;
import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.AccountStatusEnum;

import com.neueda.leap.src.Enums.OrderSideEnum;

import java.sql.Timestamp;
import java.util.List;

public interface TradingRepository {
    //the (simple) get, post, put mappings will end up here
    // consult shalini SpringBoot Rest Demo

    // Customer controller/service methods:

    public List<Customer> customers();

    Customer createCustomer(CustomerRequest request);

    Customer getCustomerById(int id);

    Customer getCustomerByEmail(String email);

    Customer resetCustomerPassword(String email, String password);

    Double getLastDayPortfolioValue(int userId);

    Double setLastDayPortfolioValue(int userId, Double value);

    Customer changeAccountStatus(ChangeAccountStatusRequest change);

    // Instrument controller/service methods:

    List<InstrumentResponse> getAllInstruments();

    InstrumentResponse getInstrumentById(int instrumentId);

    InstrumentResponse getInstrumentBySymbol(String symbol);

    // Holdings controller/service methods:

    List<HoldingResponse> getAllHoldings();

    List<HoldingResponse> getHoldingsByUserId(int userId);

    HoldingResponse getHoldingByUserIdAndInstId(int userId, int instrumentId);

    LogResponse buyInstrument(OrderRequest buyRequest, LogEntry log);

    LogResponse sellInstrument(OrderRequest sellRequest, LogEntry log);

    // OrderLog controller/service methods:

    LogEntry enterLog(LogEntry log);

    List<LogResponse> getInstrumentHistory(int instId);

    List<LogResponse> getUserHistory(int userId);

    List<LogResponse> getAllLogs();

    List<LogResponse> filterLogs(Integer customerId, OrderSideEnum side, Timestamp start, Timestamp end,
            List<Integer> instrumentIds, boolean ascending);

    // Supporting/other methods:

     Customer deductCash(OrderRequest buyRequest);

     Customer addCash(OrderRequest sellRequest);
     
     void addMoney(int userId);
}
