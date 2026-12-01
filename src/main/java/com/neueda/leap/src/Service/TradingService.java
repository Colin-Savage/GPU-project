package com.neueda.leap.src.Service;

import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.repo.TradingRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TradingService {
    private TradingRepository repository;

    public TradingService(TradingRepository repository) {
        this.repository = repository;
    }

    public ResponseEntity<List<InstrumentResponse>> getAllInstruments(){
        List<InstrumentResponse> instruments = repository.getAllInstruments();
        return new ResponseEntity<>(instruments, HttpStatus.OK);
    }

    public ResponseEntity<InstrumentResponse> getInstrumentById(int instrumentId) {
        InstrumentResponse instrument = repository.getInstrumentById(instrumentId);
        if (instrument == null) {
            throw new ResourceNotFoundException("Instrument " + instrumentId + " not found");
        }
        return new ResponseEntity<>(instrument, HttpStatus.OK);
    }

    public ResponseEntity<InstrumentResponse> getInstrumentBySymbol(String symbol) {
        InstrumentResponse instrument = repository.getInstrumentBySymbol(symbol);
        if (instrument == null) {
            throw new ResourceNotFoundException("Instrument " + symbol + " not found");
        }
        return new ResponseEntity<>(instrument, HttpStatus.OK);
    }
}
