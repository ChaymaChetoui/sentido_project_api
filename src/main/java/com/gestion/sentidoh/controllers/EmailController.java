package com.gestion.sentidoh.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gestion.sentidoh.service.EmailService;

@RestController
@RequestMapping("/test-email")
public class EmailController {

    @Autowired
    private EmailService emailService;

   
}
