package com.neueda.leap.src.repo;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@Primary
public class MyBatisTradingRepository implements TradingRepository {
    private final TradingMapper tradingMapper;

    public MyBatisTradingRepository(TradingMapper tradingMapper) {this.tradingMapper = tradingMapper;}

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
}