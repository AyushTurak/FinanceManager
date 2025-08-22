package com.example.finance.Manager.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.finance.Manager.repository.UserRepository;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/db")
    public String checkDatabaseConnection() {
        try {
            long count = userRepository.count();
            return "✅ Database is connected! Total users: " + count;
        } catch (Exception e) {
            return "❌ Failed to connect to DB: " + e.getMessage();
        }
    }
}

