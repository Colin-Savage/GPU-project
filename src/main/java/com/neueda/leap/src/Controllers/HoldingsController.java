package com.neueda.leap.src.Controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.Service.HoldingsService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/holdings")
public class HoldingsController {

    private HoldingsService holdingsService;

    public HoldingsController(HoldingsService holdingsService) {
        this.holdingsService = holdingsService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<HoldingResponse>> getHoldingsByUserId(@PathVariable int userId) {
        return holdingsService.getHoldingsByUserId(userId);
    }

    @GetMapping("/{userId}/{instrumentId}")
    public ResponseEntity<HoldingResponse> getHoldingByUserIdAndInstId(@PathVariable int userId, @PathVariable int instrumentId){
        return holdingsService.getHoldingByUserIdAndInstId(userId, instrumentId);
    }

    @PostMapping("/buy")
    public ResponseEntity<LogResponse> buyInstrument(@Valid @RequestBody OrderRequest buyRequest) {
        return holdingsService.buyInstrument(buyRequest);
    }

    @PostMapping("/sell")
    public ResponseEntity<LogResponse> sellInstrument(@Valid @RequestBody OrderRequest sellRequest){
        return holdingsService.sellInstrument(sellRequest);
    }

    @GetMapping("/value/{userId}")
    public ResponseEntity<Double> getPortfolioValue(@PathVariable int userId){
        return holdingsService.getPortfolioValue(userId);
    }

    @GetMapping("/customer/{id}/last-day-portfolio-value")
    public ResponseEntity<Double> getLastDayPortfolioValue(@PathVariable int id){
        return holdingsService.getLastDayPortfolioValue(id);
    }

    @GetMapping("/customer/{id}/percent-change")
    public ResponseEntity<Double> getPercentChange(@PathVariable int id){
        return holdingsService.getPercentChange(id);
    }

    @PutMapping("/customer/{id}/last-day-portfolio-value")
    public ResponseEntity<Double> setLastDayPortfolioValue(@PathVariable int id, @RequestBody Double value){
        return holdingsService.setLastDayPortfolioValue(id, value);
    }

    @PostMapping("/add-cash/{userId}")
        public void addCash(@PathVariable int userId){
            holdingsService.addCash(userId);
        }
}
