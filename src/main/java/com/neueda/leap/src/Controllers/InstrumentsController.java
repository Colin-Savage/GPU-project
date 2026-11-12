package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.Service.TradingService;

import org.springframework.web.bind.annotation.RequestMapping;

@RestController 
@RequestMapping()
public class InstrumentsController {
    private TradingService tradingService;

    public InstrumentsController(TradingService tradingService){
        System.out.println("InstrumentsController constructor");
        this.tradingService = tradingService;
    }
}
