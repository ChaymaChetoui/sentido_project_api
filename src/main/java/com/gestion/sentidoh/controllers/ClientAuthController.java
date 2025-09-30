package com.gestion.sentidoh.controllers;

import com.gestion.sentidoh.entities.Reservation;
import com.gestion.sentidoh.security.JwtUtil;
import com.gestion.sentidoh.security.QrCodeGenerator;
import com.gestion.sentidoh.service.ClientService;
import com.gestion.sentidoh.service.EmailService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*") 
@RequestMapping("/client-auth")
public class ClientAuthController {

    @Autowired
    private ClientService clientService;
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private EmailService emailService;
    @PostMapping("/create-reservation")
    public Map<String, Object> createReservation(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String room,
            @RequestParam String checkIn,
            @RequestParam String checkOut
    ) {
        Reservation r = clientService.createReservation(name, email, phone, room,
                LocalDate.parse(checkIn), LocalDate.parse(checkOut));

        return Map.of(
                "reservationCode", r.getReservationCode(),
                "loginToken", r.getLoginToken(),
                "loginUrl", "https://hotelapp.com/login?token=" + r.getLoginToken()
        );
    }

    @PostMapping("/login-token")
    public Map<String, Object> loginWithToken(@RequestParam String token) {
        Reservation r = clientService.loginWithToken(token);

        // ✅ Générer le JWT
        String jwt = jwtUtil.generateToken(
            r.getClient().getId(),
            r.getClient().getEmail(),   // ou .getEmail() si tu veux
            r.getClient().getRole().name()
        );

        return Map.of(
            "status", "connected",
            "clientName", r.getClient().getFirstName(),
            "roomNumber", r.getRoomNumber(),
            "checkIn", r.getCheckInDate(),
            "checkOut", r.getCheckOutDate(),
            "token", jwt // 🔥 voici ton token sécurisé
        );
    }
    @GetMapping("/qr-code")
    public ResponseEntity<byte[]> generateQrCode(@RequestParam String token) {
        try {
            String url = token;
            byte[] image = QrCodeGenerator.generateQRCodeImage(url, 300, 300);

            return ResponseEntity.ok()
                    .header("Content-Type", "image/png")
                    .body(image);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }
    @PostMapping("/access-alert")
    public ResponseEntity<String> sendAccessAlert(@RequestBody Map<String, String> request) {
        try {
            String roomNumber = request.get("roomNumber");
            String clientName = request.get("clientName");
            String accessToken = request.get("accessToken");
            String timestamp = request.get("timestamp");

            // Récupérer la réservation via le token
            Reservation r = clientService.loginWithToken(accessToken);

            // Récupérer l'email réel du client
            String clientEmail = r.getClient().getEmail();

            // Envoyer l'alerte
            emailService.sendAccessNotification(clientEmail, roomNumber, clientName, timestamp);

            return ResponseEntity.ok("Alerte email envoyée avec succès");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }


}
