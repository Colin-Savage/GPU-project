package com.neueda.leap.src.repo;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
import com.neueda.leap.src.DTOs.oldInstrumentResponse;

import org.apache.ibatis.annotations.*;

import java.util.List;


@Mapper
public interface TradingMapper {
    //This is where the actual psql queries go, also need the same functions from the Trading Repository interface
    //its possible we will  need MULTIPLE mapper interfaces AND repository Interfaces for the different tables
    // or just make one massive interface ?
    //will focus just on the customer table for dev purposes

    @Results(id = "CustomerResultMap", value = {
            @Result(property = "clientId", column = "customer_id", id = true),
            @Result(property = "firstName", column = "first_name", id = true),
            @Result(property = "lastName", column = "last_name", id = true),
            @Result(property = "email", column = "email", id = true),
            @Result(property = "password", column = "password", id = true),
            @Result(property = "createdAt", column = "created_at", id = true),
            @Result(property = "accountStatus", column = "account_status", id = true),
            @Result(property = "role", column = "customer_role", id = true),
    })

    @Select("SELECT customer_id, first_name, last_name,email, password, created_at, account_status, customer_role FROM customers")
    public List<Customer> getAllCustomers();

    // FIGURE OUT HOW TO HASH PASSWORDS
    // @Insert("INSERT INTO customers (first_name, last_name, email, password)" +
    // "VALUES (#{firstName}, #{lastName}, #{email}, #{password})")
    // @Options(useGeneratedKeys = true, keyProperty = "customerId,createdAt", keyColumn = "customer_id,created_at")
    // CustomerResponse createCustomer(CustomerRequest request);

    @Select("""
    INSERT INTO customers (first_name, last_name, email, password)
    VALUES (#{firstName}, #{lastName}, #{email}, #{password})
    RETURNING customer_id AS "customerId",
              email,
              password,
              created_at AS "createdAt",
              account_status AS "accountStatus",
              customer_role AS "role"
    """)
    CustomerResponse createCustomer(CustomerRequest request);

    @Select("""
        SELECT * FROM customers WHERE customer_id = #{id}
    """)
    Customer getCustomerById(int id);

    @Select("""
        SELECT * FROM customers WHERE email = #{email}
        """)
    Customer getCustomerByEmail(String email);
}
