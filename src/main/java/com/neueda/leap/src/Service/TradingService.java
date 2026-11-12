package com.neueda.leap.src.Service;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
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

    public List<Customer> getAllCustomers() {return repository.customers();}

    public CustomerResponse createCustomer(CustomerRequest request) {
        return repository.createCustomer(request);
    }

    public ResponseEntity<Customer> getCustomerById(int id){

        Customer customer = repository.getCustomerById(id);
        if(customer == null){
            return(new ResponseEntity<>(customer, HttpStatus.NOT_FOUND));  
        }
        return new ResponseEntity<>(customer, HttpStatus.OK);
    }

    public ResponseEntity<Customer> getCustomerByEmail(String email){
        Customer customer = repository.getCustomerByEmail(email);
        if (customer == null) {
            return(new ResponseEntity<>(customer, HttpStatus.NOT_FOUND)); 
        }
         return new ResponseEntity<>(customer, HttpStatus.OK);
    }

}
