package com.safeher.safeher.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LocationController {

    @GetMapping("/location-sharing")
    public String showLocationPage() {
        return "location-sharing";
    }
}