package com.example.kubernetes.web;

import com.example.kubernetes.service.TestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/quarkus")
public class TestController {

    private final TestService service;

    public TestController(TestService service) {
        this.service=service;
    }

    @GetMapping
    public String consultar() {
        return service.consultar();
    }
}
