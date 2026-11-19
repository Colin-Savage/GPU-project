package com.neueda.leap.src.Service;

import java.util.List;

import org.springframework.context.support.BeanDefinitionDsl.Role;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Exception.UnaffordableException;
import com.neueda.leap.src.Exception.IllegalOrderException;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.repo.TradingRepository;

@Service
public class HoldingsService {
    private TradingRepository repository;

    public HoldingsService(TradingRepository repository) {
        this.repository = repository;
    }

    public ResponseEntity<List<HoldingResponse>> getHoldingsByUserId(int userId) {
        if (repository.getCustomerById(userId) == null){
            throw new ResourceNotFoundException("Customer " + userId + " not found"); 
        }
        List<HoldingResponse> holdings = repository.getHoldingsByUserId(userId);
        return new ResponseEntity<>(holdings, HttpStatus.OK);
    }

    public ResponseEntity<HoldingResponse> buyInstrument(OrderRequest buyOrder) {
        Customer user = repository.getCustomerById(buyOrder.userId());
        buyInstrumentInvalidityChecks(buyOrder, user);
        repository.deductCash(buyOrder);
        return new ResponseEntity<>(repository.buyInstrument(buyOrder), HttpStatus.CREATED);
    }

    private void buyInstrumentInvalidityChecks(OrderRequest buyOrder, Customer user){
        if (user == null) {
            throw new ResourceNotFoundException("Customer " + buyOrder.userId() + " not found");
        }
        if (repository.getInstrumentById(buyOrder.instrumentId()) == null) {
            throw new ResourceNotFoundException("Instrument " + buyOrder.instrumentId() + " not found");
        }
        if (this.repository.getCustomerById(buyOrder.userId()).getAccountStatus() != AccountStatusEnum.ACTIVE){
            throw new IllegalOrderException("Invalid input");
        }
        if (this.repository.getCustomerById(buyOrder.userId()).getRole() != RoleEnum.CUSTOMER){
            throw new IllegalOrderException("Invalid input");
        }
        if ((buyOrder.price() * buyOrder.quantity()) > this.repository.getCustomerById(buyOrder.userId()).getCash()){
            throw new UnaffordableException("Insufficient funds");
        }
    }
}