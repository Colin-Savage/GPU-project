package com.neueda.leap.src.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import org.springframework.context.support.BeanDefinitionDsl.Role;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.OrderReasonEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;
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

    public ResponseEntity<HoldingResponse> getHoldingByUserIdAndInstId(int userId, int instrumentId){
        if (repository.getCustomerById(userId) == null){
            throw new ResourceNotFoundException("Customer " + userId + " not found"); 
        }
        if (repository.getInstrumentById(instrumentId) == null){
            throw new ResourceNotFoundException("Instrument " + instrumentId + " not found"); 
        }
        HoldingResponse holding = repository.getHoldingByUserIdAndInstId(userId, instrumentId);
        return new ResponseEntity<>(holding, HttpStatus.OK);
    }

    public ResponseEntity<LogEntry> buyInstrument(OrderRequest buyOrder) {
        Customer user = repository.getCustomerById(buyOrder.userId());
        LogEntry log = new LogEntry(buyOrder.userId(), buyOrder.instrumentId(), OrderStatusEnum.SUBMITTED, null, OrderSideEnum.BUY, buyOrder.quantity(), Timestamp.from(Instant.now()), null, buyOrder.price());
        orderValidityChecks(buyOrder, user, log);
        log.setStatus(OrderStatusEnum.ACCEPTED);
        repository.buyInstrument(buyOrder, log);
        repository.deductCash(buyOrder);
        return new ResponseEntity<>(repository.enterLog(log), HttpStatus.CREATED);
    }

    public ResponseEntity<LogEntry> sellInstrument(OrderRequest sellOrder) {
        Customer user = repository.getCustomerById(sellOrder.userId());
        LogEntry log = new LogEntry(sellOrder.userId(), sellOrder.instrumentId(), OrderStatusEnum.SUBMITTED, null, OrderSideEnum.SELL, sellOrder.quantity(), Timestamp.from(Instant.now()), null, sellOrder.price());
        orderValidityChecks(sellOrder, user, log);
        log.setStatus(OrderStatusEnum.ACCEPTED);
        repository.sellInstrument(sellOrder, log);
        repository.addCash(sellOrder);
        return new ResponseEntity<>(repository.enterLog(log), HttpStatus.CREATED);
    }


    // Validity checks, used by buy / sell methods

    private void orderValidityChecks(OrderRequest order, Customer user, LogEntry log){
        if (user == null) {
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.NONEXISTENT_ITEM);
            repository.enterLog(log);
            throw new ResourceNotFoundException("Customer " + order.userId() + " not found");
        }
        if (this.repository.getCustomerById(order.userId()).getAccountStatus() != AccountStatusEnum.ACTIVE){
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.CUSTOMER_NOT_ACTIVE);
            repository.enterLog(log);
            throw new IllegalOrderException("Inactive account");
        }
        if (this.repository.getCustomerById(order.userId()).getRole() != RoleEnum.CUSTOMER){
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.NOT_A_CUSTOMER);
            repository.enterLog(log);
            throw new IllegalOrderException("Only customers can place orders");
        }
        if (repository.getInstrumentById(order.instrumentId()) == null) {
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.NONEXISTENT_ITEM);
            repository.enterLog(log);
            throw new ResourceNotFoundException("Instrument " + order.instrumentId() + " not found");
        }
        switch (order.side()){
            case OrderSideEnum.BUY:
                if ((order.price() * order.quantity()) > this.repository.getCustomerById(order.userId()).getCash()){
                    log.setStatus(OrderStatusEnum.REJECTED);
                    log.setReason(OrderReasonEnum.INSUFFICIENT_FUNDS);
                    repository.enterLog(log);
                    throw new UnaffordableException("Insufficient funds");
                }
                break;
            case OrderSideEnum.SELL:
                if ((repository.getHoldingByUserIdAndInstId(order.userId(), order.instrumentId()) == null) || order.price() <= 0 ||
                (order.quantity() > this.repository.getHoldingByUserIdAndInstId(order.userId(), order.instrumentId()).getQuantity())){
                    log.setStatus(OrderStatusEnum.REJECTED);
                    log.setReason(OrderReasonEnum.INSUFFICIENT_HOLDINGS);
                    repository.enterLog(log);
                    throw new UnaffordableException("Insufficient holdings");
                }
                break;
        }
    }
}