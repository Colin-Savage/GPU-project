package com.neueda.leap.src.Service;

import com.neueda.leap.src.Domain.Customer;
import com.neueda.leap.src.repo.TradingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TradingService {
    private TradingRepository repository;

    public TradingService(TradingRepository repository) {
        this.repository = repository;
    }

    public List<Customer> getAllCustomers() {return repository.customers();}

}
