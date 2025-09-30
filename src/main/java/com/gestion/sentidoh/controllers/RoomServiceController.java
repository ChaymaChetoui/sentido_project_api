package com.gestion.sentidoh.controllers;

import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.gestion.sentidoh.entities.Reclamation;
import com.gestion.sentidoh.entities.RoomService;
import com.gestion.sentidoh.repository.ReclamationRepository;
import com.gestion.sentidoh.repository.RoomServiceRepository;

@RestController
@RequestMapping("/api/roomservices")
public class RoomServiceController {
    
    private final RoomServiceRepository roomServiceRepository;
    private final ReclamationRepository reclamationRepository;
    
    public RoomServiceController(RoomServiceRepository roomServiceRepository, 
                                ReclamationRepository reclamationRepository) {
        this.roomServiceRepository = roomServiceRepository;
        this.reclamationRepository = reclamationRepository;
    }
    
    // CREATE - Créer un nouveau RoomService
    @PostMapping
    public ResponseEntity<RoomService> createRoomService(@RequestBody RoomService roomService) {
        RoomService savedRoomService = roomServiceRepository.save(roomService);
        return ResponseEntity.ok(savedRoomService);
    }
    
    // READ - Récupérer tous les RoomServices
    @GetMapping
    public ResponseEntity<List<RoomService>> getAllRoomServices() {
        List<RoomService> roomServices = roomServiceRepository.findAll();
        return ResponseEntity.ok(roomServices);
    }
    
    // READ - Récupérer un RoomService par son ID
    @GetMapping("/{id}")
    public ResponseEntity<RoomService> getRoomServiceById(@PathVariable Long id) {
        Optional<RoomService> roomService = roomServiceRepository.findById(id);
        return roomService.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    // READ - Récupérer les RoomServices par spécialité
    @GetMapping("/specialite/{specialite}")
    public ResponseEntity<List<RoomService>> getRoomServicesBySpecialite(@PathVariable String specialite) {
        List<RoomService> roomServices = roomServiceRepository.findBySpecialite(specialite);
        return ResponseEntity.ok(roomServices);
    }
    
    // READ - Récupérer les RoomServices par prénom
    @GetMapping("/firstname/{firstName}")
    public ResponseEntity<List<RoomService>> getRoomServicesByFirstName(@PathVariable String firstName) {
        List<RoomService> roomServices = roomServiceRepository.findByFirstNameContainingIgnoreCase(firstName);
        return ResponseEntity.ok(roomServices);
    }
    
    // READ - Récupérer les RoomServices par nom
    @GetMapping("/lastname/{lastName}")
    public ResponseEntity<List<RoomService>> getRoomServicesByLastName(@PathVariable String lastName) {
        List<RoomService> roomServices = roomServiceRepository.findByLastNameContainingIgnoreCase(lastName);
        return ResponseEntity.ok(roomServices);
    }
    
    // READ - Récupérer les RoomServices par email
    @GetMapping("/email/{email}")
    public ResponseEntity<List<RoomService>> getRoomServicesByEmail(@PathVariable String email) {
        List<RoomService> roomServices = roomServiceRepository.findByEmail(email);
        return ResponseEntity.ok(roomServices);
    }
    
    // READ - Récupérer les réclamations assignées à un RoomService
    @GetMapping("/{id}/reclamations")
    public ResponseEntity<List<Reclamation>> getAssignedReclamations(@PathVariable Long id) {
        Optional<RoomService> roomService = roomServiceRepository.findById(id);
        
        if (roomService.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        List<Reclamation> reclamations = reclamationRepository.findByAssignedRoomServiceId(id);
        return ResponseEntity.ok(reclamations);
    }
    
    // UPDATE - Mettre à jour un RoomService existant
    @PutMapping("/{id}")
    public ResponseEntity<RoomService> updateRoomService(@PathVariable Long id, @RequestBody RoomService roomServiceDetails) {
        Optional<RoomService> existingRoomService = roomServiceRepository.findById(id);
        
        if (existingRoomService.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        RoomService roomService = existingRoomService.get();
        roomService.setFirstName(roomServiceDetails.getFirstName());
        roomService.setLastName(roomServiceDetails.getLastName());
        roomService.setEmail(roomServiceDetails.getEmail());
        roomService.setPassword(roomServiceDetails.getPassword());
        roomService.setSpecialite(roomServiceDetails.getSpecialite());
        
        RoomService updatedRoomService = roomServiceRepository.save(roomService);
        return ResponseEntity.ok(updatedRoomService);
    }
    
    // UPDATE - Mettre à jour seulement la spécialité
    @PatchMapping("/{id}/specialite")
    public ResponseEntity<RoomService> updateSpecialite(@PathVariable Long id, @RequestParam String specialite) {
        Optional<RoomService> roomService = roomServiceRepository.findById(id);
        
        if (roomService.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        RoomService rs = roomService.get();
        rs.setSpecialite(specialite);
        RoomService updatedRoomService = roomServiceRepository.save(rs);
        return ResponseEntity.ok(updatedRoomService);
    }
    
    // DELETE - Supprimer un RoomService
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoomService(@PathVariable Long id) {
        if (!roomServiceRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        
        roomServiceRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    
    // Méthode utilitaire - Vérifier si un email existe déjà
    @GetMapping("/email-exists/{email}")
    public ResponseEntity<Boolean> checkEmailExists(@PathVariable String email) {
        List<RoomService> roomServices = roomServiceRepository.findByEmail(email);
        return ResponseEntity.ok(!roomServices.isEmpty());
    }
}