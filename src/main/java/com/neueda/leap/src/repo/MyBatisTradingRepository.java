package com.neueda.leap.src.repo;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.oldInstrumentResponse;
import com.neueda.leap.src.Domain.Instrument;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@Primary
public class MyBatisTradingRepository implements TradingRepository {
    private final TradingMapper tradingMapper;
    private final InstrumentMapper instrumentMapper;
    private final HoldingsMapper holdingsMapper;

    public MyBatisTradingRepository(TradingMapper tradingMapper, InstrumentMapper instrumentMapper, HoldingsMapper holdingsMapper) {this.tradingMapper = tradingMapper;
        this.instrumentMapper = instrumentMapper;
        this.holdingsMapper = holdingsMapper;

    }

    @Override
    public List<Customer> customers() { return tradingMapper.getAllCustomers();}

    @Override
    public CustomerResponse createCustomer(CustomerRequest request) {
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
    public List<InstrumentResponse> getAllInstruments(){
        return instrumentMapper.getAllInstruments();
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
    public HoldingResponse buyInstrument(int userId, int instrumentId, int quantity) {
        return holdingsMapper.buyInstrument(userId, instrumentId, quantity);
    }
}