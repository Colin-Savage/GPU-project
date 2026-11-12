package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.Service.TradingService;

import org.springframework.web.bind.annotation.RequestMapping;

@RestController 
@RequestMapping()
public class CashAccountsController {
    private TradingService tradingService;

    public CashAccountsController(TradingService tradingService){
        System.out.println("CashAccountsController constructor");
        this.tradingService = tradingService;
    }
}
