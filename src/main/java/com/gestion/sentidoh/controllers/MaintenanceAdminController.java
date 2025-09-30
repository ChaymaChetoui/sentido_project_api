package com.gestion.sentidoh.controllers;

import com.gestion.sentidoh.entities.MaintenanceAdmin;
import com.gestion.sentidoh.repository.MaintenanceAdminRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/maintenance-admins")
public class MaintenanceAdminController {
    
    private final MaintenanceAdminRepository maintenanceAdminRepository;
    
    public MaintenanceAdminController(MaintenanceAdminRepository maintenanceAdminRepository) {
        this.maintenanceAdminRepository = maintenanceAdminRepository;
    }
   
    @PostMapping
    public ResponseEntity<MaintenanceAdmin> createMaintenanceAdmin(@RequestBody MaintenanceAdmin maintenanceAdmin) {
        MaintenanceAdmin savedAdmin = maintenanceAdminRepository.save(maintenanceAdmin);
        return ResponseEntity.ok(savedAdmin);
    }
    
    // READ - Récupérer tous les MaintenanceAdmins
    @GetMapping
    public ResponseEntity<List<MaintenanceAdmin>> getAllMaintenanceAdmins() {
        List<MaintenanceAdmin> admins = maintenanceAdminRepository.findAll();
        return ResponseEntity.ok(admins);
    }
    
    // READ - Récupérer un MaintenanceAdmin par son ID
    @GetMapping("/{id}")
    public ResponseEntity<MaintenanceAdmin> getMaintenanceAdminById(@PathVariable Long id) {
        Optional<MaintenanceAdmin> admin = maintenanceAdminRepository.findById(id);
        return admin.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
  
    // UPDATE - Mettre à jour un MaintenanceAdmin existant
    @PutMapping("/{id}")
    public ResponseEntity<MaintenanceAdmin> updateMaintenanceAdmin(@PathVariable Long id, @RequestBody MaintenanceAdmin adminDetails) {
        Optional<MaintenanceAdmin> existingAdmin = maintenanceAdminRepository.findById(id);
        
        if (existingAdmin.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        MaintenanceAdmin admin = existingAdmin.get();
        admin.setFirstName(adminDetails.getFirstName());
        admin.setLastName(adminDetails.getLastName());
        admin.setEmail(adminDetails.getEmail());
        admin.setPhoneExtension(adminDetails.getPhoneExtension());
        
        MaintenanceAdmin updatedAdmin = maintenanceAdminRepository.save(admin);
        return ResponseEntity.ok(updatedAdmin);
    }
    
    // DELETE - Supprimer un MaintenanceAdmin
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaintenanceAdmin(@PathVariable Long id) {
        if (!maintenanceAdminRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        
        maintenanceAdminRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}