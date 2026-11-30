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
import com.neueda.leap.src.Service.UsersService;

import jakarta.validation.Valid;

import com.neueda.leap.src.DTOs.*;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;



@RestController 
@RequestMapping()
public class CustomersController {

    private UsersService usersService;

    public CustomersController(UsersService usersService){
        this.usersService = usersService;
    }

    @PostMapping("/customer")
    public ResponseEntity<Customer> createCustomer(@RequestBody CustomerRequest request) {
        ResponseEntity<Customer> response = usersService.createCustomer(request);
        return response;
    }
    
    @GetMapping("/customer/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable int id){
        return usersService.getCustomerById(id);
    }

    // Probably deprecated, may not be needed later
    @GetMapping("/customer/email/{email}")
    public ResponseEntity<Customer> getCustomerByEmail(@PathVariable String email) {
        return usersService.getCustomerByEmail(email);
    }

    @PutMapping("/customer/reset-password")
        public ResponseEntity<Customer> resetCustomerPassword(@Valid @RequestBody PasswordResetRequest request) {
        return usersService.resetCustomerPassword(request.email(), request.password());
    }
    
}
