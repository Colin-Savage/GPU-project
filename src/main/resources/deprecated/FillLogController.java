package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.Service.TradingService;

import org.springframework.web.bind.annotation.RequestMapping;

@RestController 
@RequestMapping()
public class FillLogController {
    private TradingService tradingService;

    public FillLogController(TradingService tradingService){
        System.out.println("FillLogController constructor");
        this.tradingService = tradingService;
    }
}
