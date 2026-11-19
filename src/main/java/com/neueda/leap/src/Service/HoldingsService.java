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

    public ResponseEntity<LogEntry> buyInstrument(OrderRequest buyOrder) {
        Customer user = repository.getCustomerById(buyOrder.userId());
        LogEntry log = new LogEntry(buyOrder.userId(), buyOrder.instrumentId(), OrderStatusEnum.SUBMITTED, null, OrderSideEnum.BUY, buyOrder.quantity(), Timestamp.from(Instant.now()), null, buyOrder.price());
        buyInstrumentValidityChecks(buyOrder, user, log);
        log.setStatus(OrderStatusEnum.ACCEPTED);
        repository.buyInstrument(buyOrder, log);
        repository.deductCash(buyOrder);
        return new ResponseEntity<>(repository.enterLog(log), HttpStatus.CREATED);
    }

    private void buyInstrumentValidityChecks(OrderRequest buyOrder, Customer user, LogEntry log){
        if (user == null) {
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.NONEXISTENT_ITEM);
            repository.enterLog(log);
            throw new ResourceNotFoundException("Customer " + buyOrder.userId() + " not found");
        }
        if (repository.getInstrumentById(buyOrder.instrumentId()) == null) {
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.NONEXISTENT_ITEM);
            repository.enterLog(log);
            throw new ResourceNotFoundException("Instrument " + buyOrder.instrumentId() + " not found");
        }
        if (this.repository.getCustomerById(buyOrder.userId()).getAccountStatus() != AccountStatusEnum.ACTIVE){
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.CUSTOMER_NOT_ACTIVE);
            repository.enterLog(log);
            throw new IllegalOrderException("Invalid input");
        }
        if (this.repository.getCustomerById(buyOrder.userId()).getRole() != RoleEnum.CUSTOMER){
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.NOT_A_CUSTOMER);
            repository.enterLog(log);
            throw new IllegalOrderException("Invalid input");
        }
        if ((buyOrder.price() * buyOrder.quantity()) > this.repository.getCustomerById(buyOrder.userId()).getCash()){
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.INSUFFICIENT_FUNDS);
            repository.enterLog(log);
            throw new UnaffordableException("Insufficient funds");
        }
    }
}