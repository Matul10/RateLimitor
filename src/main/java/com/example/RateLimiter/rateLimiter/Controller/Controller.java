package com.example.RateLimiter.rateLimiter.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/")
public class Controller {
    @GetMapping("entry")
    public String Entry(){
        return "entered successfuly";
    }

}
