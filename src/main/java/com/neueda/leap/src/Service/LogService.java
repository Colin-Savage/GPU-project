package com.neueda.leap.src.Service;

import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.repo.TradingRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogService {
    private TradingRepository repository;

    public LogService(TradingRepository repository) {
        this.repository = repository;
    }

    public ResponseEntity<List<LogResponse>> getUserHistory(int userId) {
        if (repository.getCustomerById(userId) == null){
            throw new ResourceNotFoundException("No user with that id");
        }
        return new ResponseEntity<>(repository.getUserHistory(userId), HttpStatus.OK);
    }

    public ResponseEntity<List<LogResponse>> getInstrumentHistory(int instId){
        if (repository.getInstrumentById(instId) == null){
            throw new ResourceNotFoundException("No instrument with that id");
        }
        return new ResponseEntity<>(repository.getInstrumentHistory(instId), HttpStatus.OK);
    }
}
