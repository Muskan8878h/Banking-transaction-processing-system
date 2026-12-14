
package com.bank.banking_system.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    // Returns a simple welcome message from the API.
    @GetMapping("/api/home")
    public String home() {
        return "Welcome to Banking Management System!";
    }
}