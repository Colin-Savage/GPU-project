package com.neueda.leap.src.repo;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.oldInstrumentResponse;
import com.neueda.leap.src.Domain.Instrument;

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

    HoldingResponse buyInstrument(int userId, int instrumentId, int quantity);
}
