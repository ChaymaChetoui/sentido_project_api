package com.gestion.sentidoh.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.gestion.sentidoh.entities.MaintenanceAdmin;
import com.gestion.sentidoh.entities.RoomService;
import com.gestion.sentidoh.entities.User;
import com.gestion.sentidoh.repository.UserRepository;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

   
    @PostMapping("/maintenance")
    public ResponseEntity<?> createMaintenanceAdmin(@RequestBody MaintenanceAdmin maintenanceAdmin) {
        maintenanceAdmin.setPassword(passwordEncoder.encode(maintenanceAdmin.getPassword()));
        return ResponseEntity.ok(userRepository.save(maintenanceAdmin));
    }

    @PostMapping("/roomservice")
    public ResponseEntity<?> createRoomService(@RequestBody RoomService roomService) {
        roomService.setPassword(passwordEncoder.encode(roomService.getPassword()));
        return ResponseEntity.ok(userRepository.save(roomService));
    }

    @GetMapping("/all")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    
    @GetMapping("/maintenance/{id}")
    public ResponseEntity<?> getMaintenanceAdmin(@PathVariable int id) {
        Optional<User> user = userRepository.findById(id);
        return user.filter(u -> u instanceof MaintenanceAdmin)
                   .map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/maintenance/{id}")
    public ResponseEntity<?> updateMaintenanceAdmin(@PathVariable int id, @RequestBody MaintenanceAdmin updated) {
        Optional<User> optional = userRepository.findById(id);
        if (optional.isPresent() && optional.get() instanceof MaintenanceAdmin existing) {
            existing.setFirstName(updated.getFirstName());
            existing.setLastName(updated.getLastName());
            existing.setEmail(updated.getEmail());
            existing.setPhoneExtension(updated.getPhoneExtension());
            if (updated.getPassword() != null && !updated.getPassword().isEmpty()) {
                existing.setPassword(passwordEncoder.encode(updated.getPassword()));
            }
            return ResponseEntity.ok(userRepository.save(existing));
        }
        return ResponseEntity.notFound().build();
    }

  
    @DeleteMapping("/maintenance/{id}")
    public ResponseEntity<?> deleteMaintenanceAdmin(@PathVariable int id) {
        Optional<User> optional = userRepository.findById(id);
        if (optional.isPresent() && optional.get() instanceof MaintenanceAdmin) {
            userRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
