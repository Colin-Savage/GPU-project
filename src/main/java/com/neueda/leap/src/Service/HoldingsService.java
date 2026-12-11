package com.neueda.leap.src.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.support.BeanDefinitionDsl.Role;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.OrderReasonEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Exception.FauxnanceException;
import com.neueda.leap.src.Exception.UnaffordableException;
import com.neueda.leap.src.Exception.IllegalOrderException;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.repo.TradingRepository;

@Service
public class HoldingsService {
    private TradingRepository repository;
    private FauxnanceService fauxServe;
    private static long DUPLICATE_ORDER_CHECK_TIME = 5000;
    @Autowired private ObjectMapper objectMapper;

    public HoldingsService(TradingRepository repository, FauxnanceService fauxServe, ObjectMapper objectMapper) {
        this.repository = repository;
        this.fauxServe = fauxServe;
        this.objectMapper = objectMapper;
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

    public ResponseEntity<LogResponse> buyInstrument(OrderRequest buyOrder) {
        Customer user = repository.getCustomerById(buyOrder.userId());
        LogEntry log = new LogEntry(buyOrder.userId(), buyOrder.instrumentId(), OrderStatusEnum.SUBMITTED, null, OrderSideEnum.BUY, buyOrder.quantity(), Timestamp.from(Instant.now()), null, buyOrder.price());
        orderValidityChecks(buyOrder, user, log);
        log.setStatus(OrderStatusEnum.ACCEPTED);
        return new ResponseEntity<>(repository.buyInstrument(buyOrder, log), HttpStatus.CREATED);
    }

    public ResponseEntity<LogResponse> sellInstrument(OrderRequest sellOrder) {
        Customer user = repository.getCustomerById(sellOrder.userId());
        LogEntry log = new LogEntry(sellOrder.userId(), sellOrder.instrumentId(), OrderStatusEnum.SUBMITTED, null, OrderSideEnum.SELL, sellOrder.quantity(), Timestamp.from(Instant.now()), null, sellOrder.price());
        orderValidityChecks(sellOrder, user, log);
        log.setStatus(OrderStatusEnum.ACCEPTED);
        LogResponse response = repository.sellInstrument(sellOrder, log);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    public void addCash(int userId){
        repository.addMoney(userId);
    }

    public ResponseEntity<Double> getLastDayPortfolioValue(int userId){
        if (repository.getCustomerById(userId) == null){
            throw new ResourceNotFoundException("No user with that id");
        }
        Double val = repository.getLastDayPortfolioValue(userId);
        if (val == null){
            return new ResponseEntity<>(0.0, HttpStatus.OK);
        }
        Double newVal = this.getPortfolioValue(userId).getBody() + repository.getCustomerById(userId).getCash();
        return new ResponseEntity<>(newVal - val, HttpStatus.OK);
    }

    public ResponseEntity<Double> setLastDayPortfolioValue(int userId, Double value){
        if (value == null || value < 0){
            throw new IllegalArgumentException("Portfolio value must be a non-negative number");
        }
        if (repository.getCustomerById(userId) == null){
            throw new ResourceNotFoundException("No user with that id");
        }
        return new ResponseEntity<>(repository.setLastDayPortfolioValue(userId, value), HttpStatus.OK);
    }

    public ResponseEntity<Double> getPercentChange(int userId){
        if (repository.getCustomerById(userId) == null){
            throw new ResourceNotFoundException("No user with that id");
        }
        Double val = repository.getLastDayPortfolioValue(userId);
        if (val == null){
            return new ResponseEntity<>(0.0, HttpStatus.OK);
        }
        Double newVal = this.getPortfolioValue(userId).getBody() + (repository.getCustomerById(userId).getCash());
        Double retval = (newVal - val) / val;
        return new ResponseEntity<>(retval, HttpStatus.OK);
    }

    @SuppressWarnings("unchecked")
    public ResponseEntity<Double> getPortfolioValue(int userId){
        double retval = 0;
        List<HoldingResponse> holdings = getHoldingsByUserId(userId).getBody();
        if (holdings == null || holdings.isEmpty()) {
            return new ResponseEntity<>(0.0, HttpStatus.OK);
        }
        List<String> symbols = new ArrayList<>();
        for (HoldingResponse holding : holdings) {
            InstrumentResponse instrument = repository.getInstrumentById(holding.getInstrumentId());
            if (instrument == null) {
                throw new ResourceNotFoundException("Instrument " + holding.getInstrumentId() + " not found");
            }
            symbols.add(instrument.getSymbol());
        }

        JsonNode quotes;
        try {
            ResponseEntity<String> resp = (ResponseEntity<String>) fauxServe.quotes(String.join(",", symbols));
            quotes = objectMapper.readTree(resp.getBody()).at("/data/quotes");
        } catch (Exception e) {
            throw new FauxnanceException("Unable to retrieve quotes from Fauxnance", e);
        }
        if (!quotes.isArray() || quotes.isEmpty()) {
            throw new FauxnanceException("Fauxnance returned no quotes");
        }

        for (JsonNode quote : quotes) {
            double price = quote.path("quote").path("price").asDouble();
            String symbol = quote.path("quote").path("symbol").asText();
            InstrumentResponse instrument = repository.getInstrumentBySymbol(symbol);
            HoldingResponse holding = instrument == null ? null
                    : repository.getHoldingByUserIdAndInstId(userId, instrument.getInstrumentId());
            if (holding == null) {
                throw new FauxnanceException("Fauxnance returned a quote for unexpected symbol " + symbol);
            }
            retval += price * holding.getQuantity();
        }
        return new ResponseEntity<>(retval, HttpStatus.OK);
    }   


    // Validity checks, used by buy / sell methods

    private void orderValidityChecks(OrderRequest order, Customer user, LogEntry log){
        if (user == null) {
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.ONE_NONEXISTENT_USER);
            repository.enterLog(log);
            throw new ResourceNotFoundException("1) Customer " + order.userId() + " not found");
        }
        if (this.repository.getCustomerById(order.userId()).getAccountStatus() != AccountStatusEnum.ACTIVE){
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.TWO_CUSTOMER_NOT_ACTIVE);
            repository.enterLog(log);
            throw new IllegalOrderException("2) Inactive account");
        }
        if (repository.getInstrumentById(order.instrumentId()) == null) {
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.THREEA_NONEXISTENT_ITEM);
            repository.enterLog(log);
            throw new ResourceNotFoundException("3) Instrument " + order.instrumentId() + " not found");
        }
        if (order.quantity() <= 0){
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.FOUR_INSUFFICIENT_QUANTITY);
            repository.enterLog(log);
            throw new ResourceNotFoundException("4) Quantity must be greater than zero");
        }
        if (order.price() <= 0){
            log.setStatus(OrderStatusEnum.REJECTED);
            log.setReason(OrderReasonEnum.FIVE_PRICE_TOO_LOW);
            repository.enterLog(log);
            throw new ResourceNotFoundException("5) Price must be greater than zero");
        }
        switch (order.side()){
            case OrderSideEnum.BUY:
                if ((order.price() * order.quantity()) > this.repository.getCustomerById(order.userId()).getCash()){
                    log.setStatus(OrderStatusEnum.REJECTED);
                    log.setReason(OrderReasonEnum.SIX_INSUFFICIENT_FUNDS);
                    repository.enterLog(log);
                    throw new UnaffordableException("6) Insufficient funds");
                }
                break;
            case OrderSideEnum.SELL:
                if ((repository.getHoldingByUserIdAndInstId(order.userId(), order.instrumentId()) == null)  ||
                (order.quantity() > this.repository.getHoldingByUserIdAndInstId(order.userId(), order.instrumentId()).getQuantity())){
                    log.setStatus(OrderStatusEnum.REJECTED);
                    log.setReason(OrderReasonEnum.SEVEN_INSUFFICIENT_HOLDINGS);
                    repository.enterLog(log);
                    throw new UnaffordableException("7) Insufficient holdings");
                }
                break;
            default:
                throw new IllegalOrderException("no side");
        }
        duplicateOrderCheck(order, user, log);
    }

    private void duplicateOrderCheck(OrderRequest order, Customer user, LogEntry log){
        List<LogResponse> orderHistory =  this.repository.getUserHistory(user.getClientId());
        if (orderHistory != null && !orderHistory.isEmpty()){
            LogResponse latestOrder = orderHistory.getFirst();
            Timestamp latestOrderTime = latestOrder.getSubmittedAt();
            Timestamp now = Timestamp.from(Instant.now());
            if (((now.getTime() - latestOrderTime.getTime()) < DUPLICATE_ORDER_CHECK_TIME) && (latestOrder.getQuantity() == order.quantity()) && (latestOrder.getSide() == order.side())){
                log.setStatus(OrderStatusEnum.REJECTED);
                log.setReason(OrderReasonEnum.DUPLICATE_ORDER_SUSPECTED);
                repository.enterLog(log);
                throw new IllegalOrderException("Duplicate order suspected, try again");
            }
        } 
    }
}