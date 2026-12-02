package com.rh.employee_profil_control;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class GroqService {
    private static final Logger logger = LoggerFactory.getLogger(GroqService.class);

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String url;

    @Value("${groq.model}")
    private String model;

    public String genererQuestions(String texteCv, String nom, String poste) {
        try {
            logger.info("Début de l'appel Groq API");
            logger.debug("URL: {}, Model: {}", url, model);
            
            RestTemplate restTemplate = new RestTemplate();

            String prompt = "Tu es un expert RH. Analyse ce CV pour le poste de : " + poste + "\n" +
                "Nom employe : " + nom + "\n" +
                "CV : " + texteCv + "\n\n" +
                "Genere exactement 5 questions QCM sur les COMPETENCES GENERALES du domaine de : " + poste + "\n" +
                "PAS de questions sur le CV lui meme. Questions techniques generales du metier.\n" +
                "Chaque question a 4 choix. Une seule bonne reponse.\n" +
                "REPONDS UNIQUEMENT EN JSON SANS TEXTE AVANT OU APRES :\n" +
                "{\"competences\":[{" +
                "\"nom\":\"Nom competence\"," +
                "\"question\":\"La question\"," +
                "\"choix\":[\"Reponse A\",\"Reponse B\",\"Reponse C\",\"Reponse D\"]," +
                "\"bonne_reponse\":\"Reponse A\"}]}";

            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);

            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("messages", List.of(message));
            body.put("response_format", Map.of("type", "json_object"));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            logger.info("Envoi de la requête ...");
            
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            logger.info("Réponse reçue: status={}", response.getStatusCode());

            Map responseBody = response.getBody();
            if (responseBody == null) {
                throw new RuntimeException("Réponse vide de l'API Groq");
            }

            List choices = (List) responseBody.get("choices");
            if (choices == null || choices.isEmpty()) {
                logger.error("Pas de choices dans la réponse: {}", responseBody);
                throw new RuntimeException("Pas de réponse dans les choices");
            }

            String result = ((Map)((Map) choices.get(0)).get("message")).get("content").toString();
            logger.info("Résultat généré avec succès");
            return result;
        } catch (Exception e) {
            logger.error("Erreur lors de l'appel Groq API", e);
            throw new RuntimeException("Erreur Groq: " + e.getMessage(), e);
        }
    }
}