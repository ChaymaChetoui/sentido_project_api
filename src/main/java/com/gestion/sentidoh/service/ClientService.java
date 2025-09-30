package com.gestion.sentidoh.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gestion.sentidoh.entities.Client;
import com.gestion.sentidoh.entities.Reservation;
import com.gestion.sentidoh.repository.ClientRepository;
import com.gestion.sentidoh.repository.ReservationRepository;

import models.Role;


@Service
public class ClientService implements ClientIService{

	@Autowired
	ClientRepository clientRepository;
	@Autowired
    private ReservationRepository reservationRepo;
	
	@Autowired
	private EmailService emailService;


	@Override
	public Client createClient(Client client) {
		
		return clientRepository.save(client);
	}

	@Override
	public Client findClientById(int id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Client> findAllClients() {
		
		return clientRepository.findAll();
	}
	 

	   public Reservation createReservation(String name, String email, String phone, String room, LocalDate checkIn, LocalDate checkOut) {
    Client client = clientRepository.findByEmail(email);
    if (client == null) {
        client = new Client();
        client.setFirstName(name);
        client.setEmail(email);
        client.setPhoneNumber(phone);
        client.setRole(Role.GUEST);
        client = clientRepository.save(client);
    }

    Reservation r = new Reservation();
    r.setReservationCode("RES-" + UUID.randomUUID().toString().substring(0, 8));
    r.setLoginToken(UUID.randomUUID().toString());
    r.setRoomNumber(room);
    r.setCheckInDate(checkIn);
    r.setCheckOutDate(checkOut);
    r.setClient(client);
    r.setTokenUsed(false);

    return reservationRepo.save(r);
}

	  public Reservation loginWithToken(String token) {
    Reservation r = reservationRepo.findByLoginToken(token)
            .orElseThrow(() -> new RuntimeException("Token invalide"));
    
    // 🔥 CORRECTION : Ajoutez les paramètres manquants
    emailService.sendAccessNotification(
        r.getClient().getEmail(), 
        r.getRoomNumber(),
        r.getClient().getFirstName() + " " + r.getClient().getLastName(), // clientName
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")) // accessTime
    );

    LocalDate today = LocalDate.now();
    if (today.isBefore(r.getCheckInDate()) || today.isAfter(r.getCheckOutDate())) {
        throw new RuntimeException("Token expiré");
    }

 


    return r;
}
}
