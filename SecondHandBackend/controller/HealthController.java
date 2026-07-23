package com.ap.SecondHandBackend.controller;


import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/health")
public class HealthController {


    @GetMapping
    public String checkHealth(){

        return "Backend is running";

    }

}