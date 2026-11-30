package com.neueda.leap.src.Service;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Exception.EmailConflictException;
import com.neueda.leap.src.Exception.RegistrationException;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.repo.TradingRepository;

import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Http;
import org.springframework.context.support.BeanDefinitionDsl.Role;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsersService {
    private TradingRepository repository;
    private final Double PROMOTIONAL_CASH = 10000.00;

    private final PasswordEncoder passwordEncoder;

    public UsersService(TradingRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public ResponseEntity<Customer> createCustomer(CustomerRequest request) {
        if (repository.getCustomerByEmail(request.getEmail()) != null) {
            throw new EmailConflictException("Registration failed");
        }
        if (!isValidRegistration(request.getEmail(), request.getPassword())) {
            throw new RegistrationException("Invalid input");
        }
        if (request.getRole() == RoleEnum.CUSTOMER){
            request.setCash(PROMOTIONAL_CASH);
        } else {
            request.setCash(null);
        }
        request.setPassword(passwordEncoder.encode(request.getPassword()));
        return new ResponseEntity<>(repository.createCustomer(request), HttpStatus.CREATED);
    }

    // email needs exactly one '@' that is not the last character; neither field may contain spaces
    private boolean isValidRegistration(String email, String password) {
        int at = email.indexOf('@');
        boolean singleAt = at >= 1 && at == email.lastIndexOf('@') && at < email.length() - 1;
        return singleAt && !email.contains(" ") && !password.contains(" ");
    }

    public ResponseEntity<Customer> getCustomerById(int id){

        Customer customer = repository.getCustomerById(id);
        if(customer == null){
            throw new ResourceNotFoundException("No user with that id");
        }
        return new ResponseEntity<>(customer, HttpStatus.OK);
    }

    public ResponseEntity<Customer> getCustomerByEmail(String email){
        Customer customer = repository.getCustomerByEmail(email);
        if (customer == null) {
            throw new ResourceNotFoundException("No user with that email");
        }
         return new ResponseEntity<>(customer, HttpStatus.OK);
    }

    public ResponseEntity<Customer> resetCustomerPassword(String email, String password){
        if (password.length() <= 2){
            throw new IllegalArgumentException("Bad password");
        }
        return new ResponseEntity<>(repository.resetCustomerPassword(email, passwordEncoder.encode(password)), HttpStatus.CREATED);
    }
}