package com.rh.employee_profil_control;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/evaluations")
@CrossOrigin(origins = "*")
public class EvaluationController {
    private static final Logger logger = LoggerFactory.getLogger(EvaluationController.class);
    
    @Autowired
    private EvaluationRepository evaluationRepository;
    
    @Autowired
    private EvaluationService evaluationService;
    
    @Autowired
    private RapportService rapportService;
    
    /**
     * GET: Récupérer toutes les évaluations
     * Frontend: axios.get('http://localhost:8080/api/evaluations/toutes')
     */
    @GetMapping("/toutes")
    public ResponseEntity<?> getToutesEvaluations() {
        try {
            logger.info("Récupération de toutes les évaluations");
            return ResponseEntity.ok(evaluationRepository.findAll());
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * ⭐ POST: ENVOYER L'ÉVALUATION AU MANAGER  
     * Frontend: axios.post('http://localhost:8080/api/evaluations/{id}/envoyer-manager')
     * C'est l'action du RH pour transmettre l'évaluation au manager
     */
    @PostMapping("/{id}/envoyer-manager")
    public ResponseEntity<?> envoyerAuManager(@PathVariable Long id) {
        try {
            logger.info("Envoi évaluation {} au manager", id);
            
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            logger.info("Évaluation trouvée - Statut actuel: {}", eval.getStatut());
            
            // Passer le statut à EN_ATTENTE (en attente de l'avis du manager)
            eval.setStatut(StatutEvaluation.EN_ATTENTE);
            Evaluation updated = evaluationRepository.save(eval);
            
            logger.info("✓ Évaluation {} envoyée au manager - Nouveau statut: {}", id, updated.getStatut());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Évaluation envoyée au manager avec succès");
            response.put("id", updated.getId());
            response.put("statut", updated.getStatut());
            response.put("nomEmploye", updated.getNomEmploye());
            response.put("poste", updated.getPoste());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi au manager", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * POST: Sauvegarder une nouvelle évaluation
     * Frontend: axios.post('http://localhost:8080/api/evaluations/sauvegarder', {
     *   nomEmploye: "...",
     *   poste: "...",
     *   score: 85,
     *   verdict: "...",
     *   commentaire: "...",
     *   questionsJson: "...", (optionnel - questions générées)
     *   questionsPersonalisees: "...", (optionnel - questions RH)
     *   typeQuestions: "GENEREES|PERSONNALISEES|MIXTES" (optionnel)
     * })
     */
    @PostMapping("/sauvegarder")
    public ResponseEntity<?> sauvegarderEvaluation(@RequestBody Map<String, Object> payload) {
        try {
            logger.info("Création évaluation - Employé: {}, Poste: {}", 
                payload.get("nomEmploye"), payload.get("poste"));
            
            Evaluation eval = new Evaluation();
            eval.setNomEmploye((String) payload.get("nomEmploye"));
            eval.setPoste((String) payload.get("poste"));
            eval.setScore(((Number) payload.get("score")).intValue());
            eval.setVerdict((String) payload.get("verdict"));
            eval.setCommentaire((String) payload.get("commentaire"));
            eval.setQuestionsJson((String) payload.get("questionsJson"));
            
            // Ajouter les questions personnalisées si fournies
            if (payload.containsKey("questionsPersonalisees")) {
                eval.setQuestionsPersonalisees((String) payload.get("questionsPersonalisees"));
            }
            
            // Ajouter le type de questions si fourni
            if (payload.containsKey("typeQuestions")) {
                eval.setTypeQuestions((String) payload.get("typeQuestions"));
            }
            
            eval.setStatut(StatutEvaluation.TERMINE);
            eval.setDateCreation(new Date());
            
            Evaluation saved = evaluationRepository.save(eval);
            logger.info("Évaluation sauvegardée avec ID: {}", saved.getId());
            
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * ⭐ PUT: Mettre à jour une évaluation
     * Frontend: axios.put('http://localhost:8080/api/evaluations/{id}', {...})
     * 
     * Utilisations:
     * 1. RH envoie au Manager: statut: 'EN_ATTENTE'
     * 2. Manager envoie au RH: avisManager + statut: 'EN_ATTENTE_GENERATION'
     * 3. RH génère rapport: statut: 'RAPPORT_GENERE'
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> mettreAJourEvaluation(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        try {
            logger.info("Mise à jour évaluation ID: {} avec updates: {}", id, updates);
            
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            logger.info("Évaluation trouvée - Statut actuel: {}", eval.getStatut());
            
            // Mettre à jour le statut si fourni
            if (updates.containsKey("statut")) {
                String statut = (String) updates.get("statut");
                logger.info("Changement de statut à: {}", statut);
                eval.setStatut(StatutEvaluation.valueOf(statut));
            }
            
            // Mettre à jour l'avis du manager si fourni
            if (updates.containsKey("avisManager")) {
                eval.setAvisManager((String) updates.get("avisManager"));
                logger.info("Avis manager défini");
            }
            
            // Mettre à jour la date du rapport si fourni
            if (updates.containsKey("dateRapport")) {
                eval.setDateRapport(new Date());
            }
            
            Evaluation updated = evaluationRepository.save(eval);
            logger.info("Évaluation sauvegardée avec succès");
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Évaluation mise à jour");
            response.put("id", updated.getId());
            response.put("statut", updated.getStatut());
            response.put("avisManager", updated.getAvisManager());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.error("Statut invalide", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", "Statut invalide: " + e.getMessage());
            }});
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer une évaluation par ID
     * Frontend: axios.get('http://localhost:8080/api/evaluations/{id}')
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getEvaluationById(@PathVariable Long id) {
        try {
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            return ResponseEntity.ok(eval);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer l'avis du manager pour une évaluation
     * Frontend: axios.get('http://localhost:8080/api/evaluations/{id}/avis')
     */
    @GetMapping("/{id}/avis")
    public ResponseEntity<?> getAvisManager(@PathVariable Long id) {
        try {
            logger.info("Récupération avis manager pour évaluation ID: {}", id);
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", eval.getId());
            response.put("avisManager", eval.getAvisManager());
            response.put("statut", eval.getStatut());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de l'avis", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * POST: Soumettre l'avis du manager pour une évaluation
     * Frontend: axios.post('http://localhost:8080/api/evaluations/{id}/avis', {avisManager: "..."})
     */
    @PostMapping("/{id}/avis")
    public ResponseEntity<?> soumettreAvisManager(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload) {
        try {
            logger.info("Soumission avis manager pour évaluation ID: {}", id);
            
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            String avisManager = (String) payload.get("avisManager");
            eval.setAvisManager(avisManager);
            eval.setStatut(StatutEvaluation.EN_ATTENTE_GENERATION);
            
            Evaluation updated = evaluationRepository.save(eval);
            logger.info("Avis manager sauvegardé avec succès");
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Avis manager enregistré");
            response.put("id", updated.getId());
            response.put("statut", updated.getStatut());
            response.put("avisManager", updated.getAvisManager());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors de la soumission de l'avis", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    // ==================== ENDPOINTS MANAGER ====================
    
    /**
     * GET: Les évaluations en attente pour le manager
     * Frontend: axios.get('http://localhost:8080/api/evaluations/manager/attentes')
     */
    @GetMapping("/manager/attentes")
    public ResponseEntity<?> getEvaluationsEnAttente() {
        try {
            logger.info("Récupération des évaluations en attente pour le manager");
            List<Evaluation> evaluations = evaluationRepository.findAll().stream()
                .filter(e -> e.getStatut() == StatutEvaluation.EN_ATTENTE)
                .collect(Collectors.toList());
            return ResponseEntity.ok(evaluations);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des évaluations", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * POST: Ajouter/modifier les questions personnalisées du RH
     * Frontend: axios.post('http://localhost:8080/api/evaluations/{id}/questions-personnalisees', {
     *   questionsPersonalisees: [...],
     *   typeQuestions: "GENEREES" | "PERSONNALISEES" | "MIXTES"
     * })
     */
    @PostMapping("/{id}/questions-personnalisees")
    public ResponseEntity<?> ajouterQuestionsPersonnalisees(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload) {
        try {
            logger.info("Ajout questions personnalisées pour évaluation ID: {}", id);
            
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            String questionsJson = (String) payload.get("questionsPersonalisees");
            String typeQuestions = (String) payload.get("typeQuestions"); // "GENEREES", "PERSONNALISEES", "MIXTES"
            
            eval.setQuestionsPersonalisees(questionsJson);
            eval.setTypeQuestions(typeQuestions);
            
            Evaluation updated = evaluationRepository.save(eval);
            logger.info("Questions personnalisées sauvegardées. Type: {}", typeQuestions);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Questions personnalisées enregistrées");
            response.put("id", updated.getId());
            response.put("typeQuestions", updated.getTypeQuestions());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors de l'ajout des questions", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * POST: Générer le rapport PDF après l'avis du manager
     * Frontend: axios.post('http://localhost:8080/api/evaluations/{id}/generer-rapport')
     */
    @PostMapping("/{id}/generer-rapport")
    public ResponseEntity<?> genererRapport(@PathVariable Long id) {
        try {
            logger.info("Génération du rapport pour évaluation ID: {}", id);
            
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            // Vérifier que l'avis manager existe
            if (eval.getAvisManager() == null || eval.getAvisManager().isEmpty()) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("erreur", "L'avis du manager est requis avant de générer le rapport");
                }});
            }
            
            // Génération du rapport (simplifiée pour l'instant)
            String rapportTexte = genererRapportTexte(eval);
            byte[] pdfBytes = rapportTexte.getBytes(); // À remplacer par vrai PDF
            
            eval.setRapportPdf(pdfBytes);
            eval.setDateRapport(new Date());
            eval.setStatut(StatutEvaluation.RAPPORT_GENERE);
            
            Evaluation updated = evaluationRepository.save(eval);
            logger.info("Rapport généré avec succès");
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Rapport généré avec succès");
            response.put("id", updated.getId());
            response.put("statut", updated.getStatut());
            response.put("dateRapport", updated.getDateRapport());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors de la génération du rapport", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Télécharger le rapport PDF
     * Frontend: axios.get('http://localhost:8080/api/evaluations/{id}/rapport', {responseType: 'blob'})
     */
    @GetMapping("/{id}/rapport")
    public ResponseEntity<?> telechargerRapport(@PathVariable Long id) {
        try {
            logger.info("Téléchargement rapport pour évaluation ID: {}", id);
            
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            if (eval.getRapportPdf() == null) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("erreur", "Aucun rapport généré pour cette évaluation");
                }});
            }
            
            String filename = "rapport_" + eval.getNomEmploye() + "_" + eval.getId() + ".pdf";
            
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(eval.getRapportPdf());
        } catch (Exception e) {
            logger.error("Erreur lors du téléchargement du rapport", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * Méthode utilitaire: générer le contenu du rapport
     */
    private String genererRapportTexte(Evaluation eval) {
        StringBuilder rapport = new StringBuilder();
        rapport.append("========== RAPPORT D'ÉVALUATION ==========\n\n");
        rapport.append("Employé: ").append(eval.getNomEmploye()).append("\n");
        rapport.append("Poste: ").append(eval.getPoste()).append("\n");
        rapport.append("Date: ").append(new Date()).append("\n\n");
        
        rapport.append("--- QUESTIONS ---\n");
        rapport.append(eval.getQuestionsJson() != null ? eval.getQuestionsJson() : "Aucune question générée\n");
        rapport.append("\n");
        
        if (eval.getQuestionsPersonalisees() != null) {
            rapport.append("--- QUESTIONS PERSONNALISÉES ---\n");
            rapport.append(eval.getQuestionsPersonalisees()).append("\n\n");
        }
        
        rapport.append("--- RÉSULTATS ---\n");
        rapport.append("Score: ").append(eval.getScore()).append("%\n");
        rapport.append("Verdict: ").append(eval.getVerdict()).append("\n");
        rapport.append("Commentaire: ").append(eval.getCommentaire()).append("\n\n");
        
        rapport.append("--- AVIS MANAGER ---\n");
        rapport.append(eval.getAvisManager()).append("\n");
        
        return rapport.toString();
    }
    
    // ==================== NOUVEAUX ENDPOINTS AVEC EvaluationService ====================
    
    /**
     * POST: Créer une nouvelle évaluation
     * Frontend: axios.post('http://localhost:8080/api/evaluations/creer', {
     *   nomEmploye: "John Doe",
     *   poste: "Java Developer",
     *   typeQuestions: "GENEREES|PERSONNALISEES|MIXTES"
     * })
     */
    @PostMapping("/creer")
    public ResponseEntity<?> creerEvaluation(@RequestBody Map<String, Object> payload) {
        try {
            String nomEmploye = (String) payload.get("nomEmploye");
            String poste = (String) payload.get("poste");
            String typeQuestions = payload.getOrDefault("typeQuestions", "GENEREES").toString();
            
            logger.info("Création évaluation - Employé: {}, Poste: {}, Type: {}", 
                nomEmploye, poste, typeQuestions);
            
            Evaluation eval = evaluationService.creerEvaluation(nomEmploye, poste, typeQuestions);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Évaluation créée avec succès");
            response.put("id", eval.getId());
            response.put("nomEmploye", eval.getNomEmploye());
            response.put("poste", eval.getPoste());
            response.put("typeQuestions", eval.getTypeQuestions());
            response.put("statut", eval.getStatut());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur création évaluation", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * POST: Soumettre une évaluation avec les résultats
     * Frontend: axios.post('http://localhost:8080/api/evaluations/{id}/soumettre', {
     *   score: 85,
     *   questionsJson: "...",
     *   verdict: "BON",
     *   commentaire: "..."
     * })
     */
    @PostMapping("/{id}/soumettre")
    public ResponseEntity<?> soumettreEvaluation(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload) {
        try {
            Integer score = ((Number) payload.get("score")).intValue();
            String questionsJson = (String) payload.get("questionsJson");
            String verdict = (String) payload.get("verdict");
            String commentaire = (String) payload.get("commentaire");
            
            logger.info("Soumission évaluation ID: {}, Score: {}", id, score);
            
            Evaluation eval = evaluationService.soumettreEvaluation(id, score, questionsJson, verdict, commentaire);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Évaluation soumise avec succès");
            response.put("id", eval.getId());
            response.put("score", eval.getScore());
            response.put("statut", eval.getStatut());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur soumission évaluation", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * POST: Envoyer l'évaluation au manager
     * Frontend: axios.post('http://localhost:8080/api/evaluations/{id}/envoyer-au-manager')
     */
    @PostMapping("/{id}/envoyer-au-manager")
    public ResponseEntity<?> envoyerAuManagerNew(@PathVariable Long id) {
        try {
            logger.info("Envoi évaluation {} au manager (service)", id);
            
            Evaluation eval = evaluationService.envoyerAuManager(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Évaluation envoyée au manager");
            response.put("id", eval.getId());
            response.put("statut", eval.getStatut());
            response.put("nomEmploye", eval.getNomEmploye());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur envoi au manager", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * POST: Enregistrer l'avis du manager ET générer le rapport détaillé
     * Frontend: axios.post('http://localhost:8080/api/evaluations/{id}/avis-et-rapport', {
     *   avisManager: "Excellent candidat..."
     * })
     */
    @PostMapping("/{id}/avis-et-rapport")
    public ResponseEntity<?> enregistrerAvisEtRapport(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload) {
        try {
            String avisManager = (String) payload.get("avisManager");
            
            logger.info("Enregistrement avis et génération rapport - Évaluation ID: {}", id);
            
            Map<String, Object> result = evaluationService.enregistrerAvisManagerEtGenererRapport(id, avisManager);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Erreur enregistrement avis et rapport", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer une évaluation complète avec son rapport
     * Frontend: axios.get('http://localhost:8080/api/evaluations/{id}/complete')
     */
    @GetMapping("/{id}/complete")
    public ResponseEntity<?> getEvaluationComplete(@PathVariable Long id) {
        try {
            logger.info("Récupération évaluation complète ID: {}", id);
            
            Map<String, Object> result = evaluationService.getEvaluationComplete(id);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Erreur récupération évaluation complète", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer les évaluations archivées (anciennes)
     * Frontend: axios.get('http://localhost:8080/api/evaluations/archives')
     */
    @GetMapping("/archives")
    public ResponseEntity<?> getEvaluationsArchives() {
        try {
            logger.info("Récupération des évaluations archivées");
            
            List<Evaluation> archives = evaluationService.getEvaluationsArchives();
            
            Map<String, Object> response = new HashMap<>();
            response.put("nombre", archives.size());
            response.put("evaluations", archives);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération archives", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer les évaluations d'un employé
     * Frontend: axios.get('http://localhost:8080/api/evaluations/employe/John%20Doe')
     */
    @GetMapping("/employe/{nomEmploye}")
    public ResponseEntity<?> getEvaluationsEmploye(@PathVariable String nomEmploye) {
        try {
            logger.info("Récupération évaluations pour employé: {}", nomEmploye);
            
            List<Evaluation> evals = evaluationService.getEvaluationsEmploye(nomEmploye);
            
            Map<String, Object> response = new HashMap<>();
            response.put("nomEmploye", nomEmploye);
            response.put("nombre", evals.size());
            response.put("evaluations", evals);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération évaluations", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer les évaluations en attente d'avis manager
     * Frontend: axios.get('http://localhost:8080/api/evaluations/en-attente-avis')
     */
    @GetMapping("/en-attente-avis")
    public ResponseEntity<?> getEvaluationsEnAttenteAvisManager() {
        try {
            logger.info("Récupération évaluations en attente d'avis manager");
            
            List<Evaluation> evals = evaluationService.getEvaluationsEnAttentAvisManager();
            
            Map<String, Object> response = new HashMap<>();
            response.put("nombre", evals.size());
            response.put("evaluations", evals);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération évaluations en attente", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer les statistiques d'évaluation
     * Frontend: axios.get('http://localhost:8080/api/evaluations/stats')
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getStatistiques() {
        try {
            logger.info("Récupération statistiques d'évaluation");
            
            Map<String, Object> stats = evaluationService.getStatistiques();
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            logger.error("Erreur récupération statistiques", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * DELETE: Supprimer une évaluation
     * Frontend: axios.delete('http://localhost:8080/api/evaluations/{id}')
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerEvaluation(@PathVariable Long id) {
        try {
            logger.info("Suppression évaluation ID: {}", id);
            
            evaluationService.supprimerEvaluation(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Évaluation supprimée avec succès");
            response.put("id", id.toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur suppression évaluation", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
}
