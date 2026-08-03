package com.Ecommerce.Trends.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * A simple test controller to verify the application is running.
 */
@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping("/get")
    public String checkStatus() {
        return "Application is up and running!";
    }
}
