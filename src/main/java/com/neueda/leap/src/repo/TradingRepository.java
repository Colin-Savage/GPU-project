package com.neueda.leap.src.repo;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.OrderRequest;

import java.util.List;

public interface TradingRepository {
    //the (simple) get, post, put mappings will end up here
    // consult shalini SpringBoot Rest Demo

    public List<Customer> customers();

    CustomerResponse createCustomer(CustomerRequest request);

    Customer getCustomerById(int id);

    Customer getCustomerByEmail(String email);

    List<InstrumentResponse> getAllInstruments();

    List<HoldingResponse> getHoldingsByUserId(int userId);

    InstrumentResponse getInstrumentById(int instrumentId);

    HoldingResponse buyInstrument(OrderRequest buyRequest, LogEntry log);

    CustomerResponse deductCash(OrderRequest buyRequest);

    LogEntry enterLog(LogEntry log);
}
