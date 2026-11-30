package com.neueda.leap.src.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import org.springframework.context.support.BeanDefinitionDsl.Role;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.neueda.leap.src.DTOs.ChangeAccountStatusRequest;
import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerResponse;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.OrderReasonEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Exception.UnaffordableException;
import com.neueda.leap.src.Exception.IllegalOrderException;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.repo.TradingRepository;

@Service
public class AdminService {
    private TradingRepository repository;

    public AdminService(TradingRepository repository) {
        this.repository = repository;
    }

    public List<Customer> getAllCustomers() {return repository.customers();}
    
    public ResponseEntity<List<HoldingResponse>> getAllHoldings(){
        List<HoldingResponse> holdings = repository.getAllHoldings();
        return new ResponseEntity<>(holdings, HttpStatus.OK);
    }

    public ResponseEntity<Customer> changeAccountStatus(ChangeAccountStatusRequest change){
        if (change.userId() <= 0){
            throw new ResourceNotFoundException("Cannot have negative userId");
        }
        if (change.status() == null){
            throw new ResourceNotFoundException("Cannot set status to null");
        }
        Customer customer = repository.getCustomerById(change.userId());
        if (customer == null){
            throw new ResourceNotFoundException("Customer " + change.userId() + " not found");
        }
        Customer changed = repository.changeAccountStatus(change);
        return new ResponseEntity<>(changed, HttpStatus.OK);
    }

    public ResponseEntity<List<LogResponse>> getAllLogs(){
        return new ResponseEntity<>(repository.getAllLogs(), HttpStatus.OK);
    }
}