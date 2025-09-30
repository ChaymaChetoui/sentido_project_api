package com.gestion.sentidoh.controllers;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;

import com.gestion.sentidoh.entities.RapportMensuel;
import com.gestion.sentidoh.repository.RapportRepository;
import com.gestion.sentidoh.service.GeminiService;

@RestController
@RequestMapping("/api/rapport")
public class RapportController {

    private final GeminiService geminiService;
    private final RapportRepository rapportRepository;

    public RapportController(GeminiService geminiService, RapportRepository rapportRepository) {
        this.geminiService = geminiService;
        this.rapportRepository = rapportRepository;
    }

    @PostMapping("/analyse")
    public RapportMensuel analyser(@RequestParam String moisActuel,
                                   @RequestParam String moisPrecedent) {

        // Appel du service Gemini
        JsonNode analyseIA = geminiService.analyserRapport(moisActuel, moisPrecedent);

        // Convertir le JsonNode en String pour le stocker en base
        String analyseIAString = analyseIA.toString();

        // Créer et sauvegarder le rapport
        RapportMensuel rapport = new RapportMensuel(moisActuel, moisPrecedent, analyseIAString);
        return rapportRepository.save(rapport);
    }
    @GetMapping("/mois/{mois}/annee/{annee}")
    public List<RapportMensuel> getStatsParMois(
            @PathVariable String mois
           ) {
        return rapportRepository.findByMois(mois);
    }


}
