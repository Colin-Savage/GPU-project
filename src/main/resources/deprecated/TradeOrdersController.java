package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.Service.TradingService;

import org.springframework.web.bind.annotation.RequestMapping;

@RestController 
@RequestMapping()
public class TradeOrdersController {
    private TradingService tradingService;

    public TradeOrdersController(TradingService tradingService){
        System.out.println("TradeOrdersController constructor");
        this.tradingService = tradingService;
    }
}
