package com.neueda.leap.src.analyst_path;

import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.DTOs.*;
import com.neueda.leap.src.Service.TradingService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping("/analyst")
public class AnalystController {
    private AnalystService analystService;

    public AnalystController(AnalystService analystService){
        this.analystService = analystService;
    }

    @GetMapping("/all-customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return new ResponseEntity<>(analystService.getAllCustomers(), HttpStatus.OK);
    }

    @GetMapping("/all-instruments")
    public ResponseEntity<List<InstrumentResponse>> getAllInstruments() {
        return new ResponseEntity<>(analystService.getAllInstruments(), HttpStatus.OK);
    }

    @GetMapping("/holdings/{userId}")
    public ResponseEntity<List<HoldingResponse>> getHoldingsByUserId(@PathVariable int userId) {
        return new ResponseEntity<>(analystService.getHoldingsByUserId(userId), HttpStatus.OK);
    }

    @GetMapping("/all-logs")
    public ResponseEntity<List<LogResponse>> getAllLogs() {
        return analystService.getAllLogs();
    }

    @PutMapping("/update-database")
    public ResponseEntity<java.util.Map<String, Integer>> updateDatabase() {
        return analystService.updateDatabase();
    }

    @PutMapping("/filter-logs")
    public ResponseEntity<List<LogResponse>> filterLogs(@RequestBody FilterLogHistory filter){
        ResponseEntity<List<LogResponse>> response = analystService.filterLogs(filter);
        return response;
    }
}
