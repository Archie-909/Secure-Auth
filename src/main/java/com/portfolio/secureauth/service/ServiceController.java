package com.portfolio.secureauth.service;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class ServiceController {


    @GetMapping("/service/ping")
    public String ping(Authentication a) { return "hello " + a.getName(); }
}
