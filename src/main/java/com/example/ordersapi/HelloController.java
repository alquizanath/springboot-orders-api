package com.example.ordersapi;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String getHomeMessage() {
        return "Spring Boot Orders API is running";
    }
}