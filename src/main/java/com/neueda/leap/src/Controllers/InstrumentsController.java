package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.DTOs.*;
import com.neueda.leap.src.Service.TradingService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping()
public class InstrumentsController {
    private TradingService tradingService;

    public InstrumentsController(TradingService tradingService){
        this.tradingService = tradingService;
    }

    @GetMapping("/instruments")
    public ResponseEntity<List<InstrumentResponse>> getAllInstruments() {
        return tradingService.getAllInstruments();
    }

    @GetMapping("/instruments/{instrumentId}")
    public ResponseEntity<InstrumentResponse> getInstrumentById(@PathVariable int instrumentId) {
        return tradingService.getInstrumentById(instrumentId);
    }

    @GetMapping("/instruments/symbol/{symbol}")
    public ResponseEntity<InstrumentResponse> getInstrumentBySymbol(@PathVariable String symbol) {
        return tradingService.getInstrumentBySymbol(symbol);
    }
}
