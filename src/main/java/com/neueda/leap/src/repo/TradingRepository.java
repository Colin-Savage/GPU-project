package com.neueda.leap.src.repo;

import com.neueda.leap.src.Domain.Customer;

import java.util.List;

public interface TradingRepository {
    //the (simple) get, post, put mappings will end up here
    // consult shalini SpringBoot Rest Demo

    public List<Customer> customers();
}
