package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.Service.TradingService;

import org.springframework.web.bind.annotation.RequestMapping;

@RestController 
@RequestMapping()
public class LiveQuotesController {
    private TradingService tradingService;

    public LiveQuotesController(TradingService tradingService){
        System.out.println("LiveQuotesController constructor");
        this.tradingService = tradingService;
    }
}
