package com.neueda.leap.src.Controllers;

import com.neueda.leap.src.Domain.Customer;
import com.neueda.leap.src.Enums.*;
import com.neueda.leap.src.Service.TradingService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.neueda.leap.src.DTOs.*;


@RestController 
@RequestMapping()
public class TradingPlatformController {

    private TradingService tradingService;

    public TradingPlatformController(TradingService tradingService) {
        System.out.println("Default Trading Service Constructor");
        this.tradingService = tradingService;
    }

    //Health Check
    @GetMapping("/public/status")
    public String greet() {
        return "Yup i'm running....";
    }

    /* This does not work in dev without a proper token service
    @GetMapping("/secure")
    public String secureEndpoint(@AuthenticationPrincipal Jwt jwt){
        String username = jwt.getSubject();
        return "Classified page, authorized for " + username;
    }
     */

    @PostMapping("/customers")
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CustomerRequest request) {
        // Business logic simulation
        if ("existing@email.com".equals(request.email())) {
            throw new com.neueda.leap.src.Exception.EmailConflictException("Email issue??");
        }
        var response = new CustomerResponse(101L, request.email(), request.password(), LocalDateTime.now(), AccountStatusEnum.ACTIVE);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    //GETS ALL CUSTOMERS, PLEASE DONOT HAVE THIS IN FINAL PRODUCT
    @GetMapping("/get-customers")
    public List<Customer> getAllCustomers() {
        return tradingService.getAllCustomers();
    }

    @GetMapping("/currencies")
    public List<CurrencyResponse> listCurrencies() {
        return List.of(new CurrencyResponse(1L, "USD"), new CurrencyResponse(2L, "EUR"));
    }

    @GetMapping("/instruments")
    public List<InstrumentResponse> listInstruments() {
        Object AssetClass;
        return List.of(new InstrumentResponse(10L, 1L, "AAPL", AssetClassEnum.EQUITY_US));
    }

    @GetMapping("/instruments/{instrumentId}/quotes/latest")
    public LiveQuoteResponse getLatestQuote(@PathVariable Long instrumentId) {
        return new LiveQuoteResponse(5001L, instrumentId, 175.50, false, MarketStateEnum.OPEN, LocalDateTime.now());
    }

    @GetMapping("/cash-accounts")
    public List<CashAccountResponse> listCashAccounts() {
        return List.of(new CashAccountResponse(201L, 101L, 1L, 5000.00));
    }

    @GetMapping("/positions")
    public List<PositionResponse> listPositions() {
        return List.of(new PositionResponse(101L, 10L, 50));
    }

    @PostMapping("/order-logs")
    public ResponseEntity<OrderLogResponse> recordOrder(@RequestBody OrderLogRequest request) {
        if (request.quantity() > 10000) {
            throw new com.neueda.leap.src.Exception.IllegalOrderException("Order size exceeds maximum risk limit.");
        }
        var response = new OrderLogResponse(901L, 101L, request.instrumentId(), request.side(), request.quantity(), OrderStatusEnum.SUBMITTED, LocalDateTime.now());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/order-logs")
    public List<OrderLogResponse> listOrderLogs() {
        return List.of(new OrderLogResponse(901L, 101L, 10L, OrderSideEnum.BUY, 10, OrderStatusEnum.FILLED, LocalDateTime.now()));
    }

    @GetMapping("/order-logs/{orderLogId}")
    public OrderDetailsResponse getOrderDetails(@PathVariable Long orderLogId) {
        var log = new OrderLogResponse(orderLogId, 101L, 10L, OrderSideEnum.BUY, 10, OrderStatusEnum.FILLED, LocalDateTime.now());
        var trade = new TradeOrderResponse(8001L, orderLogId, 175.50, 10, LocalDateTime.now());
        return new OrderDetailsResponse(log, trade);
    }

    @GetMapping("/cash-accounts/{cashAccountId}/fill-logs")
    public List<FillLogResponse> listFillLogs(@PathVariable Long cashAccountId) {
        return List.of(new FillLogResponse(7001L, cashAccountId, -1755.00, "TRADE_EXECUTION", LocalDateTime.now()));
    }


}