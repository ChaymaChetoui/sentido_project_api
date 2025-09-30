package com.gestion.sentidoh.controllers;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import com.gestion.sentidoh.entities.Avis;
import com.gestion.sentidoh.entities.TauxPositifsParMois;
import com.gestion.sentidoh.entities.AspectSentiment;
import com.gestion.sentidoh.repository.AvisRepository;
import com.gestion.sentidoh.repository.TauxPositifsParMoisRepository;

@RestController
@RequestMapping("/api/avis")
@CrossOrigin(origins = "*")
public class AvisController {

	 private final AvisRepository avisRepository;
	    private final TauxPositifsParMoisRepository tauxRepository;

	    public AvisController(AvisRepository avisRepository, TauxPositifsParMoisRepository tauxRepository) {
	        this.avisRepository = avisRepository;
	        this.tauxRepository = tauxRepository;
	    }

    @PostMapping
    public Avis createAvis(@RequestBody Avis avis) {
        // Si un avis avec la même phrase originale existe déjà, on le retourne tel quel
        boolean exists = avisRepository.existsByOriginalSentence(avis.getOriginalSentence());
        if (exists) {
            // Retourner null ou lever une exception personnalisée selon ton besoin
            System.out.println("Avis déjà existant, non enregistré.");
            return null;  // Ou retourner l'existant avec une méthode findByOriginalSentence
        }

        // Ajouter la date si non fournie
        if (avis.getReviewDate() == null) {
            avis.setReviewDate(LocalDateTime.now());
        }

        // Relier les aspects à l'avis
        if (avis.getAspects() != null) {
            avis.getAspects().forEach(a -> a.setAvis(avis));
        }

        return avisRepository.save(avis);
    }
    @GetMapping("/negatifs")
    public List<Avis> getAvisNegatifsParAspect(@RequestParam String aspect) {
        return avisRepository.findByAspectNegatif(aspect);
    }

    
    @GetMapping
    public List<Avis> getAllAvis() {
        return avisRepository.findAll();
    }
 // Récupérer tous les taux positifs par mois
    @GetMapping("/taux")
    public List<TauxPositifsParMois> getAllTauxPositifsParMois() {
        return tauxRepository.findAll();
    }

    // Récupérer les taux positifs d'une année spécifique
    @GetMapping("/taux/{annee}")
    public List<TauxPositifsParMois> getTauxParAnnee(@PathVariable int annee) {
        return tauxRepository.findByAnnee(annee);
    }


@PostMapping("/taux/generate")
public List<TauxPositifsParMois> generateTauxPositifsParMois() {
    List<Avis> allAvis = avisRepository.findAll();

   
    Map<String, List<Avis>> groupedAvis = allAvis.stream()
        .filter(avis -> avis.getReviewDate() != null)
        .collect(Collectors.groupingBy(avis -> {
            LocalDateTime date = avis.getReviewDate();
            return date.getYear() + "-" + date.getMonth(); // exemple : 2025-JANUARY
        }));

    List<TauxPositifsParMois> result = new ArrayList<>();

    for (Map.Entry<String, List<Avis>> entry : groupedAvis.entrySet()) {
        String[] parts = entry.getKey().split("-");
        int annee = Integer.parseInt(parts[0]);
        Month mois = Month.valueOf(parts[1]);

        List<Avis> avisDuMois = entry.getValue();
        long total = avisDuMois.size();

        long nbAvisPositifs = avisDuMois.stream()
            .filter(avis -> avis.getAspects() != null
                && avis.getAspects().stream()
                    .anyMatch(a -> a.getSentiment().equalsIgnoreCase("positive")))
            .count();


        // Calcul du taux en pourcentage
        double taux = total > 0 ? (nbAvisPositifs * 100.0) / total : 0.0;


        // Création et sauvegarde de l'entité TauxPositifsParMois
        TauxPositifsParMois tauxMois = new TauxPositifsParMois(mois, annee, total, nbAvisPositifs, taux);
        tauxRepository.save(tauxMois);

        result.add(tauxMois);
    }

    return result;
}
@GetMapping("/period")
public List<Avis> getReviewsByPeriod(
     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
 
 return avisRepository.findByReviewDateBetween(startDate, endDate);
}

@GetMapping("/count")
public long getTotalReviews() {
 return avisRepository.count();
}

@GetMapping("/stats")
public Map<String, Object> getReviewStats() {
 Map<String, Object> stats = new HashMap<>();
 stats.put("total", avisRepository.count());
 
 long positiveCount = avisRepository.countByPositiveSentiment();
 stats.put("positive", positiveCount);
 stats.put("positivePercentage", avisRepository.count() > 0 ? 
     (positiveCount * 100.0) / avisRepository.count() : 0);
 
 return stats;
}


}