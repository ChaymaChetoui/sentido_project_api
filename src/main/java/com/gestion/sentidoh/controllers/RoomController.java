package com.gestion.sentidoh.controllers;

import com.gestion.sentidoh.entities.Room;
import com.gestion.sentidoh.repository.RoomRepository;

import jakarta.annotation.PostConstruct;
import models.RoomType;
import models.Status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "*")
public class RoomController {

    @Autowired
    private RoomRepository roomRepository;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    // Créer le dossier uploads s'il n'existe pas
    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload folder!");
        }
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Room createRoom(
        @RequestParam("roomType") RoomType roomType,
        @RequestParam("superficie") String superficie,
        @RequestParam("description") String description,
        @RequestParam(value = "image", required = false) MultipartFile image
    ) throws IOException {
        Room room = new Room();
        room.setRoomType(roomType);
        room.setSuperficie(superficie);
        room.setDescription(description);

        if (image != null && !image.isEmpty()) {
         
            String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
          
            Path filePath = Paths.get(uploadDir, fileName);
            
            Files.copy(image.getInputStream(), filePath);
            room.setImageUrl(fileName);
        }

        return roomRepository.save(room);
    }

    // Endpoint pour servir les images
    @GetMapping("/images/{filename:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
            System.out.println(">>> Lecture image : " + filePath.toString());

            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, Files.probeContentType(filePath))
                    .body(resource);
            } else {
                System.out.println(">>> Fichier introuvable ou illisible !");
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            System.out.println(">>> URL mal formée : " + e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            System.out.println(">>> Erreur d'accès fichier : " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }


    @GetMapping
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @GetMapping("/{id}")
    public Room getRoomById(@PathVariable Long id) {
        return roomRepository.findById(id).orElse(null);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Room updateRoom(
            @PathVariable Long id,
            @RequestParam("roomType") RoomType roomType,
            @RequestParam("superficie") String superficie,
            @RequestParam("description") String description,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) throws IOException {
        Room existingRoom = roomRepository.findById(id).orElse(null);
        if (existingRoom == null) {
            return null;       }

        existingRoom.setRoomType(roomType);
        existingRoom.setSuperficie(superficie);
        existingRoom.setDescription(description);
        if (image != null && !image.isEmpty()) {
              if (existingRoom.getImageUrl() != null) {
                Path oldFilePath = Paths.get(uploadDir, existingRoom.getImageUrl());
                Files.deleteIfExists(oldFilePath);
            }

            String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);
            Files.copy(image.getInputStream(), filePath);
            existingRoom.setImageUrl(fileName);
        }

        return roomRepository.save(existingRoom);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRoom(@PathVariable Long id) {
        return roomRepository.findById(id)
            .map(room -> {
                if (room.getImageUrl() != null) {
                    try {
                        Path filePath = Paths.get(uploadDir, room.getImageUrl());
                        Files.deleteIfExists(filePath);
                    } catch (IOException e) {
                        // Log l'erreur mais continue la suppression
                        System.err.println("Erreur suppression image: " + e.getMessage());
                    }
                }
                
                roomRepository.delete(room);
                return ResponseEntity.ok("Room supprimée avec succès.");
            })
            .orElse(ResponseEntity.notFound().build());
    }
}