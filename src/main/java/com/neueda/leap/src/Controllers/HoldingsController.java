package com.neueda.leap.src.Controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.Service.HoldingsService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/holdings")
public class HoldingsController {

    private HoldingsService holdingsService;

    public HoldingsController(HoldingsService holdingsService) {
        this.holdingsService = holdingsService;
    }

    // user id is passed in the path until login/JWT is wired in
    @GetMapping("/{userId}")
    public ResponseEntity<List<HoldingResponse>> getHoldingsByUserId(@PathVariable int userId) {
        return holdingsService.getHoldingsByUserId(userId);
    }

    @GetMapping("/{userId}/{instrumentId}")
    public ResponseEntity<HoldingResponse> getHoldingByUserIdAndInstId(@PathVariable int userId, @PathVariable int instrumentId){
        return holdingsService.getHoldingByUserIdAndInstId(userId, instrumentId);
    }

    @PostMapping("/buy")
    public ResponseEntity<LogEntry> buyInstrument(@Valid @RequestBody OrderRequest buyRequest) {
        return holdingsService.buyInstrument(buyRequest);
    }

    @PostMapping("/sell")
    public ResponseEntity<LogEntry> sellInstrument(@Valid @RequestBody OrderRequest sellRequest){
        return holdingsService.sellInstrument(sellRequest);
    }
}
