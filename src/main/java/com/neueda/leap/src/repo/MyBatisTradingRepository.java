package com.neueda.leap.src.repo;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerInsertParameters;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
@Primary
public class MyBatisTradingRepository implements TradingRepository {
    private final TradingMapper tradingMapper;

    public MyBatisTradingRepository(TradingMapper tradingMapper) {this.tradingMapper = tradingMapper;}

    @Override
    public List<Customer> customers() { return tradingMapper.getAllCustomers();}

    @Override
    public CustomerResponse createCustomer(CustomerRequest request) {
        CustomerInsertParameters parameters = new CustomerInsertParameters(request);
        int rowsInserted = tradingMapper.createCustomer(parameters);
        if (rowsInserted != 1) {
            throw new IllegalStateException("Expected to insert one customer, but inserted " + rowsInserted);
        }

        Long customerId = Objects.requireNonNull(parameters.getCustomerId(),
                "The database did not return the generated customer_id");
        var createdAt = Objects.requireNonNull(parameters.getCreatedAt(),
                "The database did not return the generated created_at");

        return new CustomerResponse(customerId, request.email(), request.password(),
                createdAt.toLocalDateTime(), AccountStatusEnum.ACTIVE);
    }
}
