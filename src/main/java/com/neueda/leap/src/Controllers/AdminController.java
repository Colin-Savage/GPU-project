package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.neueda.leap.src.Service.AdminService;
import com.neueda.leap.src.Service.HoldingsService;
import com.neueda.leap.src.Service.LogService;
import com.neueda.leap.src.Service.TradingService;
import com.neueda.leap.src.Service.UsersService;

import jakarta.validation.Valid;

import com.neueda.leap.src.DTOs.*;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PutMapping;



@RestController 
@RequestMapping("/admin")
public class AdminController {

    private UsersService usersService;
    private HoldingsService holdingsService;
    private LogService logService;
    private AdminService adminService;

    public AdminController(UsersService usersService, HoldingsService holdingsService, LogService logService, AdminService adminService){
        this.usersService = usersService;
        this.holdingsService = holdingsService;
        this.logService = logService;
        this.adminService = adminService;
    }
    
    @GetMapping("/all-customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return new ResponseEntity<>(adminService.getAllCustomers(), HttpStatus.OK);
    }

    @GetMapping("/all-holdings")
    public ResponseEntity<List<HoldingResponse>> getAllHoldings() {
        return adminService.getAllHoldings();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<HoldingResponse>> getHoldingsByUserId(@PathVariable int userId) {
        return holdingsService.getHoldingsByUserId(userId);
    }

    @GetMapping("/{userId}/{instrumentId}")
    public ResponseEntity<HoldingResponse> getHoldingByUserIdAndInstId(@PathVariable int userId, @PathVariable int instrumentId){
        return holdingsService.getHoldingByUserIdAndInstId(userId, instrumentId);
    }
    
    @GetMapping("/history/{id}")
    public ResponseEntity<List<LogResponse>> getUserHistory(@PathVariable int id) {
        ResponseEntity<List<LogResponse>> response = logService.getUserHistory(id);
        return response;
    }

    @GetMapping("/all-logs")
    public ResponseEntity<List<LogResponse>> getAllLogs(){
        ResponseEntity<List<LogResponse>> response = adminService.getAllLogs();
        return response;
    }

    @PutMapping("/filter-logs")
    public ResponseEntity<List<LogResponse>> filterLogs(@RequestBody FilterLogHistory filter){
        ResponseEntity<List<LogResponse>> response = adminService.filterLogs(filter);
        return response;
    }

    @PutMapping("/change-status")
    public ResponseEntity<Customer> changeAccountStatus(@RequestBody ChangeAccountStatusRequest change){
        ResponseEntity<Customer> response = adminService.changeAccountStatus(change);
        return response;
    }

    @PostMapping("/buy")
    public ResponseEntity<LogResponse> buyInstrument(@Valid @RequestBody OrderRequest buyRequest) {
        return holdingsService.buyInstrument(buyRequest);
    }

    @PostMapping("/sell")
    public ResponseEntity<LogResponse> sellInstrument(@Valid @RequestBody OrderRequest sellRequest){
        return holdingsService.sellInstrument(sellRequest);
    }
}
