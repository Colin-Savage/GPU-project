package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.Service.TradingService;

import org.springframework.web.bind.annotation.RequestMapping;

@RestController 
@RequestMapping()
public class StatusTableController {
    private TradingService tradingService;

    public StatusTableController(TradingService tradingService){
        System.out.println("StatusTableController constructor");
        this.tradingService = tradingService;
    }
}
