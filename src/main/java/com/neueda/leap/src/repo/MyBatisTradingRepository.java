package com.neueda.leap.src.repo;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.OrderRequest;

import jakarta.validation.Valid;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Repository
@Primary
public class MyBatisTradingRepository implements TradingRepository {
    private final TradingMapper tradingMapper;
    private final InstrumentMapper instrumentMapper;
    private final HoldingsMapper holdingsMapper;

    public MyBatisTradingRepository(TradingMapper tradingMapper, InstrumentMapper instrumentMapper, HoldingsMapper holdingsMapper) {
        this.tradingMapper = tradingMapper;
        this.instrumentMapper = instrumentMapper;
        this.holdingsMapper = holdingsMapper;
    }

    @Override
    public List<Customer> customers() { return tradingMapper.getAllCustomers();}

    @Override
    public CustomerResponse createCustomer(@Valid @RequestBody CustomerRequest request) {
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
    public HoldingResponse buyInstrument(OrderRequest buyRequest) {
        return holdingsMapper.buyInstrument(buyRequest);
    }

    @Override 
    public CustomerResponse deductCash(OrderRequest buyRequest){
        return tradingMapper.deductCash(buyRequest.userId(), buyRequest.quantity(), buyRequest.price());
    }
}