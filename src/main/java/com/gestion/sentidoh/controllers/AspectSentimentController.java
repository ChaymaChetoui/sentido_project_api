package com.gestion.sentidoh.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gestion.sentidoh.service.AspectSentimentService;

@RestController
@RequestMapping("/api")
public class AspectSentimentController {

    @Autowired
    private AspectSentimentService service;

    @GetMapping("/aspect-stats")
    public Map<String, Map<String, Long>> getAspectStats() {
        return service.getStatsPerAspect();
    }
}
