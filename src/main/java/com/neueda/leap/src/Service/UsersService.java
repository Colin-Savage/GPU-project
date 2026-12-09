package com.neueda.leap.src.Service;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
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
import java.util.regex.Pattern;

@Service
public class UsersService {
    private static final Pattern NAME_PATTERN = Pattern.compile("[A-Za-z'-]{2,20}");
    // starts with a letter, ends with a letter or digit, and only uses letters, digits and . _ + - around the '@'
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Za-z](?:[A-Za-z0-9._+@-]*[A-Za-z0-9])?");
    private static final Pattern CONSECUTIVE_PUNCTUATION = Pattern.compile("[._+@-]{2}");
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
        String reason = isValidRegistration(request.getFirstName(), request.getLastName(), request.getEmail(), request.getPassword());
        if (!reason.isEmpty()) {
            throw new RegistrationException(reason);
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
    private String isValidRegistration(String firstName, String lastName, String email, String password) {
        String message = "";
        if (firstName == null || lastName == null || email == null || password == null) {
            message = "Cannot have empty fields.";
        }
        if(password.length() < 8){
            message = "Password must be at least 8 characters.";
        }
        if (password.contains(" ")){
            message = "Password cannot contain a space.";
        }
        if (!NAME_PATTERN.matcher(firstName).matches() && !NAME_PATTERN.matcher(lastName).matches()){
            message = "Name must be between 2 and 20 letters";
        }
        int at = email.indexOf('@');
        boolean emailChecks = (at >= 1 && at == email.lastIndexOf('@') && at < email.length() - 1)
                && EMAIL_PATTERN.matcher(email).matches()
                && !CONSECUTIVE_PUNCTUATION.matcher(email).find()
                && email.indexOf('.', at) > at;
        if (!emailChecks){
            message = "Malformed email.";
        }
        return message;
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

    public ResponseEntity<Double> getLastDayPortfolioValue(int userId){
        if (repository.getCustomerById(userId) == null){
            throw new ResourceNotFoundException("No user with that id");
        }
        Double val = repository.getLastDayPortfolioValue(userId);
        if (val == null){
            return new ResponseEntity<>(0.0, HttpStatus.OK);
        }
        return new ResponseEntity<>(val, HttpStatus.OK);
    }

    public ResponseEntity<Double> setLastDayPortfolioValue(int userId, Double value){
        if (value == null || value < 0){
            throw new IllegalArgumentException("Portfolio value must be a non-negative number");
        }
        if (repository.getCustomerById(userId) == null){
            throw new ResourceNotFoundException("No user with that id");
        }
        return new ResponseEntity<>(repository.setLastDayPortfolioValue(userId, value), HttpStatus.OK);
    }

    public ResponseEntity<Customer> resetCustomerPassword(String email, String password){
        if (password.length() <= 2){
            throw new IllegalArgumentException("Bad password");
        }
        return new ResponseEntity<>(repository.resetCustomerPassword(email, passwordEncoder.encode(password)), HttpStatus.CREATED);
    }
}