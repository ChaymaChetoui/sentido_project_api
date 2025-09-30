package com.gestion.sentidoh.service;

import java.util.List;

import com.gestion.sentidoh.entities.Client;

public interface ClientIService{
  public Client createClient (Client client);
  public Client findClientById(int id);
  public List<Client> findAllClients();
}
