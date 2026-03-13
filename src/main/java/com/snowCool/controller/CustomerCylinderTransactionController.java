package com.snowCool.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.snowCool.config.JwtUtil;

@RestController
@RequestMapping("/api/customer-cylinder-transactions")
public class CustomerCylinderTransactionController {

    @Autowired
    private JwtUtil jwtUtil;

    // Other methods...

    private void someMethod() {
        // Example of replacing static call with instance method
        String token = jwtUtil.generateToken("someUsername", "someRole");
        // ...
    }
}
