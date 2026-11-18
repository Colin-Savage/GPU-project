package com.neueda.leap.src.Service;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
import com.neueda.leap.src.repo.TradingRepository;

import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Http;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class UsersService {
    private TradingRepository repository;

    public UsersService(TradingRepository repository) {
        this.repository = repository;
    }

    public List<Customer> getAllCustomers() {return repository.customers();}

    public ResponseEntity<CustomerResponse> createCustomer(CustomerRequest request) {
        ResponseEntity<Customer> emailExistsCheck = getCustomerByEmail(request.getEmail());
        if (emailExistsCheck.getStatusCode() == HttpStatus.OK){
            return new ResponseEntity<>(null, HttpStatus.CONFLICT);
        }
        if (request.getEmail().contains("@") && !request.getEmail().contains(" ") && !request.getPassword().contains(" ")){
            String[] vals = request.getEmail().split("@");
            if (vals.length == 2) {
                return new ResponseEntity<>(repository.createCustomer(request), HttpStatus.CREATED);
            }
        }
        return new ResponseEntity<>(null, HttpStatus.UNPROCESSABLE_ENTITY);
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