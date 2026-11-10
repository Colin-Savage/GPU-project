package com.neueda.leap.src.repo;

import com.neueda.leap.src.Domain.Customer;
import com.neueda.leap.src.Service.TradingService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Primary
public class MyBatisTradingRepository implements TradingRepository {
    private TradingMapper tradingMapper;

    public MyBatisTradingRepository(TradingMapper tradingMapper) {this.tradingMapper = tradingMapper;}

    @Override
    public List<Customer> customers() { return tradingMapper.getAllCustomers();}

}
