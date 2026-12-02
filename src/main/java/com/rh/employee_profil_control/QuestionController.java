package com.rh.employee_profil_control;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Contrôleur pour gérer les questions d'évaluation
 * Permet au RH de créer ses propres questions personnalisées
 */
@RestController
@RequestMapping("/api/questions")
@CrossOrigin(origins = "*")
public class QuestionController {
    private static final Logger logger = LoggerFactory.getLogger(QuestionController.class);
    
    @Autowired
    private EvaluationRepository evaluationRepository;
    
    private ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * GET: Récupérer les questions d'une évaluation (générées + personnalisées)
     * Frontend: axios.get('http://localhost:8080/api/questions/{evaluationId}')
     */
    @GetMapping("/{evaluationId}")
    public ResponseEntity<?> getQuestions(@PathVariable Long evaluationId) {
        try {
            logger.info("Récupération des questions pour évaluation {}", evaluationId);
            
            Evaluation eval = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée"));
            
            Map<String, Object> response = new HashMap<>();
            response.put("evaluationId", eval.getId());
            response.put("typeQuestions", eval.getTypeQuestions());
            
            // Questions générées par l'IA
            if (eval.getQuestionsJson() != null) {
                try {
                    response.put("questionsGenerees", objectMapper.readValue(eval.getQuestionsJson(), Object.class));
                } catch (Exception e) {
                    response.put("questionsGenerees", eval.getQuestionsJson());
                }
            }
            
            // Questions personnalisées par le RH
            if (eval.getQuestionsPersonalisees() != null) {
                try {
                    response.put("questionsPersonalisees", objectMapper.readValue(eval.getQuestionsPersonalisees(), Object.class));
                } catch (Exception e) {
                    response.put("questionsPersonalisees", eval.getQuestionsPersonalisees());
                }
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des questions", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * POST: Ajouter/Remplacer les questions personnalisées du RH
     * Frontend: axios.post('http://localhost:8080/api/questions/{evaluationId}/personnalisees', {
     *   questions: [
     *     {
     *       nom: "Gestion de projet",
     *       question: "Qu'est-ce qu'une dépendance?",
     *       choix: ["A", "B", "C", "D"],
     *       bonneReponse: "A"
     *     }
     *   ],
     *   typeQuestions: "PERSONNALISEES" (ou "MIXTES" pour garder les deux)
     * })
     */
    @PostMapping("/{evaluationId}/personnalisees")
    public ResponseEntity<?> ajouterQuestionsPersonalisees(
            @PathVariable Long evaluationId,
            @RequestBody Map<String, Object> payload) {
        try {
            logger.info("Ajout questions personnalisées pour évaluation {}", evaluationId);
            
            Evaluation eval = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée"));
            
            List<?> questions = (List<?>) payload.get("questions");
            String typeQuestions = (String) payload.get("typeQuestions"); // "PERSONNALISEES" ou "MIXTES"
            
            if (questions == null || questions.isEmpty()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("erreur", "Au moins une question est requise");
                }});
            }
            
            // Sérialiser les questions en JSON
            String questionsJson = objectMapper.writeValueAsString(questions);
            eval.setQuestionsPersonalisees(questionsJson);
            eval.setTypeQuestions(typeQuestions);
            
            Evaluation updated = evaluationRepository.save(eval);
            logger.info("Questions personnalisées sauvegardées - Type: {}, Nombre: {}", 
                typeQuestions, questions.size());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Questions personnalisées ajoutées");
            response.put("evaluationId", updated.getId());
            response.put("nombre", questions.size());
            response.put("typeQuestions", updated.getTypeQuestions());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors de l'ajout des questions personnalisées", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * DELETE: Supprimer les questions personnalisées
     * Frontend: axios.delete('http://localhost:8080/api/questions/{evaluationId}/personnalisees')
     */
    @DeleteMapping("/{evaluationId}/personnalisees")
    public ResponseEntity<?> supprimerQuestionsPersonalisees(@PathVariable Long evaluationId) {
        try {
            logger.info("Suppression questions personnalisées pour évaluation {}", evaluationId);
            
            Evaluation eval = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée"));
            
            eval.setQuestionsPersonalisees(null);
            eval.setTypeQuestions("GENEREES"); // Revenir aux questions générées
            
            Evaluation updated = evaluationRepository.save(eval);
            logger.info("Questions personnalisées supprimées");
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Questions personnalisées supprimées");
            response.put("evaluationId", updated.getId());
            response.put("typeQuestions", updated.getTypeQuestions());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
}
