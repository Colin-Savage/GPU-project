package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.Service.TradingService;

import org.springframework.web.bind.annotation.RequestMapping;

@RestController 
@RequestMapping()
public class OrderLogController {
    private TradingService tradingService;

    public OrderLogController(TradingService tradingService){
        System.out.println("OrderLogController constructor");
        this.tradingService = tradingService;
    }
}
