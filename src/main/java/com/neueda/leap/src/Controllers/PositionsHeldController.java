package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.Service.TradingService;

import org.springframework.web.bind.annotation.RequestMapping;

@RestController 
@RequestMapping()
public class PositionsHeldController {
    private TradingService tradingService;

    public PositionsHeldController(TradingService tradingService){
        System.out.println("PositionsHeldController constructor");
        this.tradingService = tradingService;
    }
}
