package com.neueda.leap.src.Service;

import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.oldInstrumentResponse;
import com.neueda.leap.src.Domain.Instrument;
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
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(instrument, HttpStatus.OK);
    }
}
