package com.gestion.sentidoh.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.gestion.sentidoh.entities.Reclamation;
// IMPORT AJOUTÉ
import com.gestion.sentidoh.entities.RoomService;
import com.gestion.sentidoh.repository.ReclamationRepository;
import com.gestion.sentidoh.repository.RoomServiceRepository;

import models.ReclamationStatus;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/reclamations")
public class ReclamationController {
    
    private final ReclamationRepository reclamationRepository;
    private final RoomServiceRepository roomServiceRepository;
    
    public ReclamationController(ReclamationRepository reclamationRepository, 
                                   RoomServiceRepository roomServiceRepository) {
        this.reclamationRepository = reclamationRepository;
        this.roomServiceRepository = roomServiceRepository;
    }
    
    // CREATE - Créer une nouvelle réclamation
    @PostMapping ("/client")
    public ResponseEntity<Reclamation> createReclamation(@RequestBody Reclamation reclamation) {
    	System.out.println("Requête de réclamation reçue : " + reclamation); 
    	if (reclamation.getDate() == null) {
    	        reclamation.setDate(LocalDateTime.now());
    	    }
        Reclamation savedReclamation = reclamationRepository.save(reclamation);
        return ResponseEntity.ok(savedReclamation);
    }
    
    // READ - Récupérer toutes les réclamations
    @GetMapping
    public ResponseEntity<List<Reclamation>> getAllReclamations() {
        List<Reclamation> reclamations = reclamationRepository.findAll();
        return ResponseEntity.ok(reclamations);
    }
    
    // READ - Récupérer une réclamation par son ID
    @GetMapping("/{id}")
    public ResponseEntity<Reclamation> getReclamationById(@PathVariable Long id) {
        Optional<Reclamation> reclamation = reclamationRepository.findById(id);
        return reclamation.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    // READ - Récupérer les réclamations par numéro de chambre
    @GetMapping("/room/{roomNumber}")
    public ResponseEntity<List<Reclamation>> getReclamationsByRoom(@PathVariable Integer roomNumber) {
        List<Reclamation> reclamations = reclamationRepository.findByRoomNumber(roomNumber);
        return ResponseEntity.ok(reclamations);
    }
    
    // READ - Récupérer les réclamations par statut
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Reclamation>> getReclamationsByStatus(@PathVariable ReclamationStatus status) {
        List<Reclamation> reclamations = reclamationRepository.findByStatus(status);
        return ResponseEntity.ok(reclamations);
    }
    
    // UPDATE - Mettre à jour une réclamation existante
    @PutMapping("/{id}")
    public ResponseEntity<Reclamation> updateReclamation(@PathVariable Long id, @RequestBody Reclamation reclamationDetails) {
        Optional<Reclamation> existingReclamation = reclamationRepository.findById(id);
        
        if (existingReclamation.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Reclamation reclamation = existingReclamation.get();
        reclamation.setText(reclamationDetails.getText());
        reclamation.setStatus(reclamationDetails.getStatus());
        reclamation.setRoomNumber(reclamationDetails.getRoomNumber());
        reclamation.setAssignedRoomService(reclamationDetails.getAssignedRoomService());
        
        Reclamation updatedReclamation = reclamationRepository.save(reclamation);
        return ResponseEntity.ok(updatedReclamation);
    }
    
    // UPDATE - Changer le statut d'une réclamation
    @PatchMapping("/{id}/status")
    public ResponseEntity<Reclamation> updateReclamationStatus(@PathVariable Long id, @RequestParam ReclamationStatus status) {
        Optional<Reclamation> reclamation = reclamationRepository.findById(id);
        
        if (reclamation.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Reclamation rec = reclamation.get();
        rec.setStatus(status);
        Reclamation updatedReclamation = reclamationRepository.save(rec);
        return ResponseEntity.ok(updatedReclamation);
    }
    
    // DELETE - Supprimer une réclamation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReclamation(@PathVariable Long id) {
        if (!reclamationRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        
        reclamationRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    
    // Assigner une réclamation à un RoomService
    @PostMapping("/{reclamationId}/assign/{roomServiceId}")
    public ResponseEntity<Reclamation> assignToRoomService(@PathVariable Long reclamationId, @PathVariable Long roomServiceId) {
        Optional<Reclamation> reclamationOpt = reclamationRepository.findById(reclamationId);
        Optional<RoomService> roomServiceOpt = roomServiceRepository.findById(roomServiceId);
        
        if (reclamationOpt.isEmpty() || roomServiceOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        
        Reclamation reclamation = reclamationOpt.get();
        RoomService roomService = roomServiceOpt.get();
        
        // Utiliser la méthode utilitaire pour gérer la relation bidirectionnelle
        roomService.addReclamation(reclamation);
        
        // Sauvegarder les deux entités (la cascade peut être configurée si nécessaire)
        reclamationRepository.save(reclamation);
        roomServiceRepository.save(roomService);
        
        return ResponseEntity.ok(reclamation);
    }
    @PatchMapping("/{id}/signature")
    public ResponseEntity<Reclamation> addSignature(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String signature = body.get("signature");
        Reclamation rec = reclamationRepository.findById(id).orElseThrow();
        rec.setSignature(signature);
        return ResponseEntity.ok(reclamationRepository.save(rec));
    }

}