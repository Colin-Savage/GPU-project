package com.neueda.leap.src.Controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.neueda.leap.src.DTOs.BuyRequest;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.Service.HoldingsService;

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

    @PostMapping("/buy")
    public ResponseEntity<HoldingResponse> buyInstrument(@RequestBody BuyRequest buyRequest) {
        return holdingsService.buyInstrument(buyRequest.userId(), buyRequest.instrumentId(), buyRequest.quantity());
    }
}
