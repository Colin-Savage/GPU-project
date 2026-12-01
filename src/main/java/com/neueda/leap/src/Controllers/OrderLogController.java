package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.Service.LogService;
import com.neueda.leap.src.Service.TradingService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController 
@RequestMapping("/logs")
public class OrderLogController {
    private LogService logService;

    public OrderLogController(LogService logService){
        // get auditable records
        this.logService = logService;
    }

    @GetMapping("/history/{id}")
    public ResponseEntity<List<LogResponse>> getUserHistory(@PathVariable int id) {
        ResponseEntity<List<LogResponse>> response = logService.getUserHistory(id);
        return response;
    }

    @GetMapping("/instrument/{id}")
    public ResponseEntity<List<LogResponse>> getInstrumentHistory(@PathVariable int id){
        return logService.getInstrumentHistory(id);
    }

}
