package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping()
public class TempController {
    
    @GetMapping("/greet")
    public String greet() {
        return "hello";
    }
    
    @GetMapping("/secure")
    public String secureEndpoint(@AuthenticationPrincipal Jwt jwt){
        String username = jwt.getSubject();
        return "Classified page, authorized for " + username;
    }
}