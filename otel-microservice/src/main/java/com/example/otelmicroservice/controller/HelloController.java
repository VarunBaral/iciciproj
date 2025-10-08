package com.example.otelmicroservice.controller;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.MDC;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.otelmicroservice.service.HelloService;

@RestController
@RequestMapping("/api")
public class HelloController {

    private final HelloService helloService;

    public HelloController(HelloService helloService) {
        this.helloService = helloService;
    }

    @GetMapping("/hello")
    public Map<String, String> sayHello(@RequestParam(name = "name", defaultValue = "World") String name) {
        MDC.put("username", name);
        MDC.put("endpoint", "GET /api/hello");

        try {
            String message = helloService.getHelloMessage(name);
            MDC.put("result", "hello_returned");

            Map<String, String> resp = new HashMap<>();
            resp.put("message", message);
            return resp;
        } finally {
            MDC.clear();
        }
    }
}
