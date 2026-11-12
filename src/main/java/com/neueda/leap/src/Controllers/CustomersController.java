package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.neueda.leap.src.Service.TradingService;
import com.neueda.leap.src.DTOs.*;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping()
public class CustomersController {

    private TradingService tradingService;

    public CustomersController(TradingService tradingService){
        System.out.println("CustomersController constructor");
        this.tradingService = tradingService;
    }

    @PostMapping("/customer")
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CustomerRequest request) {
        CustomerResponse response = tradingService.createCustomer(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    //GETS ALL CUSTOMERS, PLEASE DO NOT HAVE THIS IN FINAL PRODUCT
    @GetMapping("/all-customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return new ResponseEntity<>(tradingService.getAllCustomers(), HttpStatus.OK);
    }
    
    @GetMapping("/customer/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable int id){
        return tradingService.getCustomerById(id);
    }

    @GetMapping("/customer/email/{email}")
    public ResponseEntity<Customer> getCustomerByEmail(@PathVariable  String email) {
        return tradingService.getCustomerByEmail(email);
    }
    
}
