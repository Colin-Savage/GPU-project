package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.Service.TradingService;

import org.springframework.web.bind.annotation.RequestMapping;

@RestController 
@RequestMapping()
public class CustomersController {
    private TradingService tradingService;

    public CustomersController(TradingService tradingService){
        System.out.println("CustomersController constructor");
        this.tradingService = tradingService;
    }
}
