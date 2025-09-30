package com.gestion.sentidoh.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gestion.sentidoh.repository.RapportRepository;

@Service
public class GeminiService {

    private final WebClient webClient;
    private final String apiKey;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RapportRepository rapportRepository;

    public GeminiService(WebClient.Builder builder, 
                         @Value("${gemini.api.key}") String apiKey,
                         RapportRepository rapportRepository) {
        this.apiKey = apiKey;
        this.rapportRepository = rapportRepository;
        this.webClient = builder
                .baseUrl("https://generativelanguage.googleapis.com")
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public JsonNode analyserRapport(String moisActuel, String moisPrecedent) {
        try {
            // Construction du prompt structuré JSON avec instructions plus strictes
        	String prompt = String.format(
        		    "Vous êtes un expert en stratégie hôtelière et expérience client. Voici deux résumés d’avis clients :\n" +
        		    "Mois actuel : %s\nMois précédent : %s\n\n" +
        		    "Analysez les différences avec un œil stratégique. Votre objectif est d’aider la direction de l’hôtel à :\n" +
        		    "- Identifier les tendances (attentes clients, améliorations, points critiques)\n" +
        		    "- Proposer des actions concrètes classées par priorité\n" +
        		    "- Déduire des profils types de clients si possible\n" +
        		    "- Suggérer des idées innovantes pour améliorer l’expérience globale (digital, accueil, services...)\n\n" +
        		    "Format strict à respecter (en JSON sans markdown) :\n" +
        		    "{\n" +
        		    "  \"pointsFort\": [\"...\"],\n" +
        		    "  \"pointsFaibles\": [\"...\"],\n" +
        		    "  \"conseilsCourtTerme\": [\"...\"],\n" +
        		    "  \"conseilsMoyenTerme\": [\"...\"],\n" +
        		    "  \"conseilsLongTerme\": [\"...\"],\n" +
        		    "  \"resume\": \"...\"\n" +
        		    "}\n\n" +
        		    "Règles : Pas de markdown, ni de texte hors JSON. Utilisez des phrases professionnelles, concrètes, utiles pour un hôtel."
        		, moisActuel, moisPrecedent);



            // Construction du payload JSON pour l'API Gemini
            ObjectNode requestBody = objectMapper.createObjectNode();
            ObjectNode contents = objectMapper.createObjectNode();
            ObjectNode parts = objectMapper.createObjectNode();
            ObjectNode textPart = objectMapper.createObjectNode();

            textPart.put("text", prompt);
            parts.set("parts", objectMapper.createArrayNode().add(textPart));
            contents.set("contents", objectMapper.createArrayNode().add(parts));
            requestBody.setAll((ObjectNode) contents);

            // Appel API Gemini
            String response = webClient.post()
                    .uri("/v1/models/gemini-1.5-flash:generateContent?key=" + apiKey)
                    .bodyValue(requestBody.toString())
                    .retrieve()
                    .onStatus(status -> status.isError(),
                              clientResponse -> clientResponse.bodyToMono(String.class)
                                                             .map(body -> new RuntimeException("Erreur API: " + body))
                    )
                    .bodyToMono(String.class)
                    .block();

            // Parser la réponse JSON de Gemini
            JsonNode rootNode = objectMapper.readTree(response);

            if (rootNode.has("candidates") && rootNode.get("candidates").size() > 0) {
                String jsonText = rootNode.get("candidates")
                                          .get(0)
                                          .path("content")
                                          .path("parts")
                                          .get(0)
                                          .path("text")
                                          .asText();

                // Nettoyer le texte pour supprimer les éventuelles balises markdown
                String cleanedJsonText = cleanJsonResponse(jsonText);

                try {
                    // Parser le texte généré en JSON
                    JsonNode parsedJson = objectMapper.readTree(cleanedJsonText);
                    return parsedJson; // Renvoie JSON utilisable côté front
                } catch (Exception e) {
                    // Fallback si JSON mal formé - créer une structure par défaut
                    return createDefaultResponse();
                }
            } else {
                // Retourner une réponse par défaut si aucune réponse de l'IA
                return createDefaultResponse();
            }

        } catch (Exception e) {
            // En cas d'erreur, retourner une réponse par défaut
            return createDefaultResponse();
        }
    }

    /**
     * Nettoie la réponse JSON pour supprimer les balises markdown
     */
    private String cleanJsonResponse(String jsonText) {
        // Supprimer les balises ```json et ```
        String cleaned = jsonText.replaceAll("```json", "").replaceAll("```", "");
        
        // Supprimer les espaces blancs en début et fin
        cleaned = cleaned.trim();
        
        // Vérifier si c'est un JSON valide
        try {
            objectMapper.readTree(cleaned);
            return cleaned;
        } catch (Exception e) {
            // Si ce n'est pas un JSON valide, essayer d'extraire le JSON
            return extractJsonFromText(cleaned);
        }
    }

    /**
     * Essaye d'extraire un JSON d'un texte qui peut contenir autre chose
     */
    private String extractJsonFromText(String text) {
        // Chercher la première occurrence de { et la dernière occurrence de }
        int startIdx = text.indexOf('{');
        int endIdx = text.lastIndexOf('}');
        
        if (startIdx >= 0 && endIdx > startIdx) {
            String potentialJson = text.substring(startIdx, endIdx + 1);
            try {
                objectMapper.readTree(potentialJson);
                return potentialJson;
            } catch (Exception e) {
                // Continuer à essayer d'autres méthodes
            }
        }
        
        // Fallback: retourner une structure JSON par défaut
        return "{\"pointsFort\":[\"Impossible d'analyser la réponse\"],\"pointsFaibles\":[\"Problème technique\"],\"conseils\":[\"Veuillez réessayer plus tard\"],\"resume\":\"Erreur d'analyse technique\"}";
    }

    /**
     * Crée une réponse JSON par défaut en cas d'erreur
     */
    private JsonNode createDefaultResponse() {
        try {
            String defaultJson = "{" +
                "\"pointsFort\": [\"Données indisponibles pour l'analyse\"]," +
                "\"pointsFaibles\": [\"Service temporairement indisponible\"]," +
                "\"conseils\": [\"Veuillez réessayer ultérieurement\"]," +
                "\"resume\": \"Analyse impossible pour le moment\"" +
            "}";
            return objectMapper.readTree(defaultJson);
        } catch (Exception e) {
            // Fallback ultime
            ObjectNode fallback = objectMapper.createObjectNode();
            fallback.put("erreur", "Service d'analyse indisponible");
            return fallback;
        }
    }
}