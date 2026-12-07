package com.neueda.leap.src.Controllers;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.neueda.leap.src.Service.FauxnanceService;
import com.neueda.leap.src.Service.TradingService;
import com.neueda.leap.src.Service.UsersService;
import com.neueda.leap.src.DTOs.*;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping()
public class FauxnanceController {

    private FauxnanceService fauxnanceService;

    public FauxnanceController(FauxnanceService fauxnanceService){
        this.fauxnanceService=fauxnanceService;
    }

    @GetMapping("/fauxnance/health")
    public ResponseEntity<?> health() {
        return fauxnanceService.health();
    }

    @GetMapping("/fauxnance/quote/{symbol}")
    public  ResponseEntity<?> quote(@PathVariable("symbol") String symbol) {
        return fauxnanceService.quote(symbol);
    }

    @GetMapping("/fauxnance/quotes/{symbols}")
    public  ResponseEntity<?> quotes(@PathVariable("symbols") String symbols) {
        return fauxnanceService.quotes(symbols);
    }
    
    @GetMapping("fauxnance/candles/{symbol}")
    public ResponseEntity<?> getMethodName(@PathVariable("symbol") String symbol) {
        return fauxnanceService.candles(symbol);
    }
    
    
}