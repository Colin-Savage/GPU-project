package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;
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
    @Autowired
    private JdbcTemplate jdbcTemplate;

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

    @GetMapping("/customer/{id}/last-day-portfolio-value")
    public ResponseEntity<Double> getLastDayPortfolioValue(@PathVariable int id){
        return usersService.getLastDayPortfolioValue(id);
    }

    @PutMapping("/customer/{id}/last-day-portfolio-value")
    public ResponseEntity<Double> setLastDayPortfolioValue(@PathVariable int id, @RequestParam Double value){
        return usersService.setLastDayPortfolioValue(id, value);
    }

    // Probably deprecated, may not be needed later
    @GetMapping("/customer/email/{email}")
    public ResponseEntity<Customer> getCustomerByEmail(@PathVariable String email) {
        return usersService.getCustomerByEmail(email);
    }

    //Hunter did this. He knows its smelly. He wants to put codeoderant on it. 
    @GetMapping("/customer/search")
    public ResponseEntity<List<SupportUserSearchResult>> searchCustomers(@RequestParam String query) {
        String term = query == null ? "" : query.trim();
        if (term.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }

        String pattern = "%" + term + "%";
        List<SupportUserSearchResult> matches = jdbcTemplate.query("""
                SELECT user_id, first_name, last_name, email, user_status
                FROM users
                WHERE user_role = 'CUSTOMER'
                  AND (first_name ILIKE ? OR last_name ILIKE ? OR email ILIKE ?)
                ORDER BY last_name, first_name, email
                """,
                (result, row) -> new SupportUserSearchResult(
                        result.getInt("user_id"),
                        result.getString("first_name"),
                        result.getString("last_name"),
                        result.getString("email"),
                        result.getString("user_status")),
                pattern, pattern, pattern);
        return ResponseEntity.ok(matches);
    }

    public record SupportUserSearchResult(int userId, String firstName, String lastName, String email, String accountStatus) {}
}
