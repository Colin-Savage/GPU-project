package com.neueda.leap.src.repo;

import com.neueda.leap.src.Domain.Customer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;


@Mapper
public interface TradingMapper {
    //This is where the actual psql queries go, also need the same functions from the Trading Repository interface
    //its possible we will  need MULTIPLE mapper interfaces AND repository Interfaces for the different tables
    // or just make one massive interface ?
    //will focus just on the customer table for dev purposes

    @Results(id = "CustomerResultMap", value = {
            @Result(property = "clientId", column = "customer_id", id = true),
            @Result(property = "email", column = "email", id = true),
            @Result(property = "password", column = "password", id = true),
            @Result(property = "createdAt", column = "created_at", id = true),
            @Result(property = "accountStatus", column = "account_status", id = true),
    })

    @Select("SELECT customer_id, email, password, created_at, account_status FROM customer")
    public List<Customer> getAllCustomers();

}
