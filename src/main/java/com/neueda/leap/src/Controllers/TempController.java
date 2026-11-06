package com.neueda.leap.src.Controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping()
public class TempController {
    
    @GetMapping("/greet")
    public String greet() {
        return "hello";
    }
    
}
