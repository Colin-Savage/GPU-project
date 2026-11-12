package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.DTOs.*;
import com.neueda.leap.src.Service.TradingService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping()
public class InstrumentsController {
    private TradingService tradingService;

    public InstrumentsController(TradingService tradingService){
        this.tradingService = tradingService;
    }

    @GetMapping("/instruments")
    public ResponseEntity<List<oldInstrumentResponse>> getAllInstruments() {
        return tradingService.getAllInstruments();
    }
}
