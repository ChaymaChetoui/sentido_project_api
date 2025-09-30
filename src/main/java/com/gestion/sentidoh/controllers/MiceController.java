package com.gestion.sentidoh.controllers;
import jakarta.annotation.PostConstruct;

import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.gestion.sentidoh.entities.MiceService;
import com.gestion.sentidoh.repository.MiceRepository;

import java.io.IOException;

@RestController
@RequestMapping("/api/mices")
@CrossOrigin(origins = "*")
public class MiceController {
	@Autowired
    private MiceRepository miceRepository;

    @Value("${file.upload-dir:uploads/mices}")
    private String uploadDir;

   
    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload folder for MICE!");
        }
    }

    // Création MICE avec plusieurs images
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MiceService createMice(
            @RequestParam String miceName,
            @RequestParam String superficie,
            @RequestParam String description,
            @RequestParam(value = "images", required = false) List<MultipartFile> images
    ) throws IOException {

    	MiceService mice = new MiceService();
        mice.setMiceName(miceName);
        mice.setSuperficie(superficie);
        mice.setDescription(description);

        if (images != null && !images.isEmpty()) {
            List<String> imageNames = new ArrayList();
            for (MultipartFile image : images) {
                String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
                Path filePath = Paths.get(uploadDir, fileName);
                Files.copy(image.getInputStream(), filePath);
                imageNames.add(fileName);
            }
            mice.setImageUrl(String.join(",", imageNames));
        }

        return miceRepository.save(mice);
    }

    // Récupérer toutes les images
    @GetMapping("/images/{filename:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, Files.probeContentType(filePath))
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Récupérer tous les MICE services
    @GetMapping
    public List<MiceService> getAllMices() {
        return miceRepository.findAll();
    }

    // Récupérer un MICE par ID
    @GetMapping("/{id}")
    public MiceService getMiceById(@PathVariable Long id) {
        return miceRepository.findById(id).orElse(null);
    }

    // Update MICE (avec ajout ou remplacement d’images)
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MiceService updateMice(
            @PathVariable Long id,
            @RequestParam String miceName,
            @RequestParam String superficie,
            @RequestParam String description,
            @RequestParam(value = "images", required = false) List<MultipartFile> images
    ) throws IOException {

    	MiceService existing = miceRepository.findById(id).orElse(null);
        if (existing == null) return null;

        existing.setMiceName(miceName);
        existing.setSuperficie(superficie);
        existing.setDescription(description);

        if (images != null && !images.isEmpty()) {
            // Supprimer les anciennes images
            if (existing.getImageUrl() != null) {
                for (String img : existing.getImageUrl().split(",")) {
                    Files.deleteIfExists(Paths.get(uploadDir, img));
                }
            }
            // Ajouter les nouvelles
            List<String> imageNames = new ArrayList<>();
            for (MultipartFile image : images) {
                String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
                Path filePath = Paths.get(uploadDir, fileName);
                Files.copy(image.getInputStream(), filePath);
                imageNames.add(fileName);
            }
            existing.setImageUrl(String.join(",", imageNames));
        }

        return miceRepository.save(existing);
    }

    // Supprimer un MICE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMice(@PathVariable Long id) {
        return miceRepository.findById(id)
                .map(mice -> {
                    if (mice.getImageUrl() != null) {
                        for (String img : mice.getImageUrl().split(",")) {
                            try {
                                Files.deleteIfExists(Paths.get(uploadDir, img));
                            } catch (IOException e) {
                                System.err.println("Erreur suppression image: " + e.getMessage());
                            }
                        }
                    }
                    miceRepository.delete(mice);
                    return ResponseEntity.ok("MICE service supprimé avec succès.");
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
