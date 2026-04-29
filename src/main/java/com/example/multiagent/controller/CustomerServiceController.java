package com.example.multiagent.controller;

import com.example.multiagent.model.CustomerResponse;
import com.example.multiagent.service.CustomerService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer-service")
@CrossOrigin
public class CustomerServiceController {

    private final CustomerService customerService;

    public CustomerServiceController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/chat")
    public CustomerResponse chat(@RequestBody ChatRequest request) {
        return customerService.handleRequest(request.message());
    }

    public record ChatRequest(String message) {
    }
}
