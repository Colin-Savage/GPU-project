package com.neueda.leap.src.Controllers;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.Enums.*;
import com.neueda.leap.src.Service.TradingService;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import com.neueda.leap.src.DTOs.*;


@RestController 
@RequestMapping()
public class TradingPlatformController {

    private TradingService tradingService;

    public TradingPlatformController(TradingService tradingService) {
        this.tradingService = tradingService;
    }

    //Health Check
    @GetMapping("/public/status")
    public String greet() {
        return "Yup i'm running....";
    }

    //This does not work in dev without a proper token service
    @GetMapping("/secure")
    public String secureEndpoint(@AuthenticationPrincipal Jwt jwt){
        String username = jwt.getSubject();
        return "Classified page, authorized for " + username;
    }

}