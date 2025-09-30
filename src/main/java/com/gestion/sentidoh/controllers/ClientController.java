package com.gestion.sentidoh.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gestion.sentidoh.entities.Client;
import com.gestion.sentidoh.service.ClientIService;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/client")
public class ClientController {
	@Autowired
	ClientIService iServiceClient;
	@GetMapping("/all")
    public List<Client> getall(){
		System.out.println("Get all clients called");
        return iServiceClient.findAllClients();
    }

	@PostMapping("/add")
    public ResponseEntity<Client> addClient(@RequestBody Client client) {
  
        Client addedClient = iServiceClient.createClient(client);

      
        return new ResponseEntity<>(addedClient, HttpStatus.CREATED);
    }

}
