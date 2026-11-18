package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.Service.TradingService;

import org.springframework.web.bind.annotation.RequestMapping;

@RestController 
@RequestMapping()
public class CurrenciesController {
    private TradingService tradingService;

    public CurrenciesController(TradingService tradingService){
        System.out.println("CurrenciesController constructor");
        this.tradingService = tradingService;
    }
}
