package com.neueda.leap.src.Service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.repo.TradingRepository;

@Service
public class HoldingsService {
    private TradingRepository repository;

    public HoldingsService(TradingRepository repository) {
        this.repository = repository;
    }

    public ResponseEntity<List<HoldingResponse>> getHoldingsByUserId(int userId) {
        List<HoldingResponse> holdings = repository.getHoldingsByUserId(userId);
        return new ResponseEntity<>(holdings, HttpStatus.OK);
    }

    public ResponseEntity<HoldingResponse> buyInstrument(int userId, int instrumentId, int quantity) {
        if (quantity <= 0) {
            return new ResponseEntity<>(null, HttpStatus.UNPROCESSABLE_ENTITY);
        }
        if (repository.getCustomerById(userId) == null || repository.getInstrumentById(instrumentId) == null) {
            return new ResponseEntity<>(null, HttpStatus.OK);
        }
        return new ResponseEntity<>(repository.buyInstrument(userId, instrumentId, quantity), HttpStatus.CREATED);
    }
}
