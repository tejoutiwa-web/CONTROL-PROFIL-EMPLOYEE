package com.rh.employee_profil_control;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/questions-personnalisees")
@CrossOrigin(origins = "*")
public class QuestionPersonnaliseeController {
    private static final Logger logger = LoggerFactory.getLogger(QuestionPersonnaliseeController.class);
    
    @Autowired
    private QuestionPersonnaliseeService questionService;
    
    /**
     * POST: Créer une nouvelle question personnalisée
     * Frontend: axios.post('http://localhost:8080/api/questions-personnalisees', {
     *   poste: "...",
     *   domaine: "...",
     *   question: "...",
     *   choixA: "...",
     *   choixB: "...",
     *   choixC: "...",
     *   choixD: "...",
     *   bonneReponse: "A",
     *   creePar: "RH_NAME"
     * })
     */
    @PostMapping
    public ResponseEntity<?> creerQuestion(@RequestBody QuestionPersonnalisee question) {
        try {
            logger.info("Création question personnalisée - Poste: {}", question.getPoste());
            
            if (question.getPoste() == null || question.getPoste().isEmpty()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("erreur", "Le poste est obligatoire");
                }});
            }
            
            QuestionPersonnalisee created = questionService.creerQuestion(question);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Question créée avec succès");
            response.put("id", created.getId());
            response.put("poste", created.getPoste());
            response.put("question", created.getQuestion());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur création question", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer toutes les questions pour un poste
     * Frontend: axios.get('http://localhost:8080/api/questions-personnalisees/poste/Java Developer')
     */
    @GetMapping("/poste/{poste}")
    public ResponseEntity<?> getQuestionsParPoste(@PathVariable String poste) {
        try {
            logger.info("Récupération questions pour poste: {}", poste);
            List<QuestionPersonnalisee> questions = questionService.getQuestionsParPoste(poste);
            
            Map<String, Object> response = new HashMap<>();
            response.put("poste", poste);
            response.put("nombre", questions.size());
            response.put("questions", questions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération questions", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer toutes les questions pour un domaine
     * Frontend: axios.get('http://localhost:8080/api/questions-personnalisees/domaine/Compétences Techniques')
     */
    @GetMapping("/domaine/{domaine}")
    public ResponseEntity<?> getQuestionsParDomaine(@PathVariable String domaine) {
        try {
            logger.info("Récupération questions pour domaine: {}", domaine);
            List<QuestionPersonnalisee> questions = questionService.getQuestionsParDomaine(domaine);
            
            Map<String, Object> response = new HashMap<>();
            response.put("domaine", domaine);
            response.put("nombre", questions.size());
            response.put("questions", questions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération questions", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer toutes les questions actives
     * Frontend: axios.get('http://localhost:8080/api/questions-personnalisees/toutes')
     */
    @GetMapping("/toutes")
    public ResponseEntity<?> getToutesQuestionsActives() {
        try {
            logger.info("Récupération de toutes les questions actives");
            List<QuestionPersonnalisee> questions = questionService.getToutesQuestionsActives();
            
            Map<String, Object> response = new HashMap<>();
            response.put("nombre", questions.size());
            response.put("questions", questions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération questions", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer une question par ID
     * Frontend: axios.get('http://localhost:8080/api/questions-personnalisees/1')
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getQuestionById(@PathVariable Long id) {
        try {
            logger.info("Récupération question ID: {}", id);
            var question = questionService.getQuestionById(id);
            
            if (question.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(question.get());
        } catch (Exception e) {
            logger.error("Erreur récupération question", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * PUT: Mettre à jour une question
     * Frontend: axios.put('http://localhost:8080/api/questions-personnalisees/1', { ... })
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateQuestion(@PathVariable Long id, @RequestBody QuestionPersonnalisee questionDetails) {
        try {
            logger.info("Mise à jour question ID: {}", id);
            QuestionPersonnalisee updated = questionService.updateQuestion(id, questionDetails);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Question mise à jour avec succès");
            response.put("id", updated.getId());
            response.put("question", updated.getQuestion());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur mise à jour question", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * DELETE: Désactiver une question (soft delete)
     * Frontend: axios.delete('http://localhost:8080/api/questions-personnalisees/1/desactiver')
     */
    @DeleteMapping("/{id}/desactiver")
    public ResponseEntity<?> desactiverQuestion(@PathVariable Long id) {
        try {
            logger.info("Désactivation question ID: {}", id);
            questionService.desactiverQuestion(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Question désactivée avec succès");
            response.put("id", id.toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur désactivation question", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * DELETE: Supprimer définitivement une question
     * Frontend: axios.delete('http://localhost:8080/api/questions-personnalisees/1')
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerQuestion(@PathVariable Long id) {
        try {
            logger.info("Suppression question ID: {}", id);
            questionService.supprimerQuestion(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Question supprimée avec succès");
            response.put("id", id.toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur suppression question", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Compter les questions pour un poste
     * Frontend: axios.get('http://localhost:8080/api/questions-personnalisees/count/Java Developer')
     */
    @GetMapping("/count/{poste}")
    public ResponseEntity<?> countQuestions(@PathVariable String poste) {
        try {
            long count = questionService.countQuestionsParPoste(poste);
            
            Map<String, Object> response = new HashMap<>();
            response.put("poste", poste);
            response.put("nombre", count);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur comptage questions", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
}
