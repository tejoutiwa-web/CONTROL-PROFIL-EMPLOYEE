package com.rh.employee_profil_control;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.Date;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class EvaluationService {
    private static final Logger logger = LoggerFactory.getLogger(EvaluationService.class);
    
    @Autowired
    private EvaluationRepository evaluationRepository;
    
    @Autowired
    private QuestionPersonnaliseeService questionPersonnaliseeService;
    
    @Autowired
    private RapportService rapportService;
    
    @Autowired
    private ProductiviteService productiviteService;
    
    @Autowired
    private GroqService groqService;
    
    private ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Créer une nouvelles évaluation avec questions (générées, personnalisées ou mixtes)
     */
    public Evaluation creerEvaluation(String nomEmploye, String poste, String typesQuestions) {
        try {
            logger.info("Création évaluation - Employé: {}, Poste: {}, Type: {}", 
                nomEmploye, poste, typesQuestions);
            
            Evaluation evaluation = new Evaluation();
            evaluation.setNomEmploye(nomEmploye);
            evaluation.setPoste(poste);
            evaluation.setTypeQuestions(typesQuestions);
            evaluation.setStatut(StatutEvaluation.EN_COURS);
            evaluation.setDateCreation(new Date());
            
            // Charger les questions selon le type
            if ("GENEREES".equals(typesQuestions)) {
                // Les questions sont générées lorsque l'employé passe le test
                logger.info("Type: Questions générées par IA seules");
            } else if ("PERSONNALISEES".equals(typesQuestions)) {
                // Charger les questions personnalisées pour ce poste
                List<QuestionPersonnalisee> questions = questionPersonnaliseeService.getQuestionsParPoste(poste);
                if (questions.isEmpty()) {
                    throw new RuntimeException("Aucune question personnalisée trouvée pour le poste: " + poste);
                }
                evaluation.setQuestionsPersonalisees(objectMapper.writeValueAsString(questions));
                logger.info("✓ {} questions personnalisées chargées", questions.size());
            } else if ("MIXTES".equals(typesQuestions)) {
                // Charger les questions personnalisées (les générées seront ajoutées lors du test)
                List<QuestionPersonnalisee> questions = questionPersonnaliseeService.getQuestionsParPoste(poste);
                evaluation.setQuestionsPersonalisees(objectMapper.writeValueAsString(questions));
                logger.info("✓ {} questions personnalisées chargées (mixte)", questions.size());
            }
            
            Evaluation saved = evaluationRepository.save(evaluation);
            logger.info("✓ Évaluation créée - ID: {}", saved.getId());
            return saved;
            
        } catch (Exception e) {
            logger.error("Erreur création évaluation", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Soumettre une évaluation complétée avec le score et les réponses
     */
    public Evaluation soumettreEvaluation(Long id, Integer score, String questionsJson, String verdict, String commentaire) {
        try {
            logger.info("Soumission évaluation ID: {}, Score: {}", id, score);
            
            Evaluation evaluation = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            evaluation.setScore(score);
            evaluation.setQuestionsJson(questionsJson); // JSON avec les réponses
            evaluation.setVerdict(verdict);
            evaluation.setCommentaire(commentaire);
            evaluation.setStatut(StatutEvaluation.COMPLETEE);
            
            Evaluation updated = evaluationRepository.save(evaluation);
            logger.info("✓ Évaluation {} soumise - Statut: COMPLETEE", id);
            return updated;
            
        } catch (Exception e) {
            logger.error("Erreur soumission évaluation", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Envoyer l'évaluation au manager pour avis
     */
    public Evaluation envoyerAuManager(Long id) {
        try {
            logger.info("Envoi évaluation {} au manager", id);
            
            Evaluation evaluation = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            if (!StatutEvaluation.COMPLETEE.equals(evaluation.getStatut())) {
                throw new RuntimeException("L'évaluation doit être complétée avant envoi au manager");
            }
            
            evaluation.setStatut(StatutEvaluation.EN_ATTENTE_AVIS_MANAGER);
            Evaluation updated = evaluationRepository.save(evaluation);
            
            logger.info("✓ Évaluation {} envoyée au manager", id);
            return updated;
            
        } catch (Exception e) {
            logger.error("Erreur envoi au manager", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Enregistrer l'avis du manager et générer le rapport détaillé
     */
    public Map<String, Object> enregistrerAvisManagerEtGenererRapport(Long id, String avisManager) {
        try {
            logger.info("Enregistrement avis manager et génération rapport - Évaluation ID: {}", id);
            
            Evaluation evaluation = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            // 1. Enregistrer l'avis du manager
            evaluation.setAvisManager(avisManager);
            evaluation.setDateAvisManager(new Date());
            evaluation.setStatut(StatutEvaluation.RAPPORT_GENERE);
            evaluationRepository.save(evaluation);
            
            logger.info("✓ Avis manager enregistré");
            
            // 2. Générer le rapport détaillé
            RapportDetaille rapport = rapportService.genererRapportDetaille(id, avisManager);
            
            logger.info("✓ Rapport détaillé généré - ID rapport: {}", rapport.getId());
            
            // 3. Créer la réponse
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Avis manager enregistré et rapport généré avec succès");
            response.put("evaluationId", id);
            response.put("rapportId", rapport.getId());
            response.put("nomEmploye", evaluation.getNomEmploye());
            response.put("score", evaluation.getScore());
            response.put("verdict", rapport.getVerdict());
            response.put("statut", evaluation.getStatut());
            
            return response;
            
        } catch (Exception e) {
            logger.error("Erreur enregistrement avis et génération rapport", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer une évaluation avec tous ses détails
     */
    public Map<String, Object> getEvaluationComplete(Long id) {
        try {
            Evaluation evaluation = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            Map<String, Object> result = new HashMap<>();
            result.put("evaluation", evaluation);
            
            // Ajouter le rapport s'il existe
            if (evaluation.getRapportDetailleId() != null) {
                Optional<RapportDetaille> rapport = rapportService.getRapportById(evaluation.getRapportDetailleId());
                rapport.ifPresent(r -> result.put("rapport", r));
            }
            
            return result;
        } catch (Exception e) {
            logger.error("Erreur récupération évaluation complète", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer les évaluations archivées (anciennes employés)
     */
    public List<Evaluation> getEvaluationsArchives() {
        try {
            logger.info("Récupération des évaluations archivées");
            return evaluationRepository.findAll()
                .stream()
                .filter(e -> !StatutEvaluation.EN_COURS.equals(e.getStatut()))
                .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Erreur récupération archives", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer les évaluations d'un employé
     */
    public List<Evaluation> getEvaluationsEmploye(String nomEmploye) {
        try {
            logger.info("Récupération évaluations pour employé: {}", nomEmploye);
            return evaluationRepository.findByNomEmploye(nomEmploye);
        } catch (Exception e) {
            logger.error("Erreur récupération évaluations", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer les évaluations en attente d'avis manager
     */
    public List<Evaluation> getEvaluationsEnAttentAvisManager() {
        try {
            logger.info("Récupération évaluations en attente d'avis manager");
            return evaluationRepository.findAll()
                .stream()
                .filter(e -> StatutEvaluation.EN_ATTENTE_AVIS_MANAGER.equals(e.getStatut()))
                .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Erreur récupération évaluations en attente", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Supprimer une évaluation
     */
    public void supprimerEvaluation(Long id) {
        try {
            logger.info("Suppression évaluation ID: {}", id);
            if (!evaluationRepository.existsById(id)) {
                throw new RuntimeException("Évaluation non trouvée - ID: " + id);
            }
            evaluationRepository.deleteById(id);
            logger.info("✓ Évaluation {} supprimée", id);
        } catch (Exception e) {
            logger.error("Erreur suppression évaluation", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Obtenir des statistiques d'évaluation
     */
    public Map<String, Object> getStatistiques() {
        try {
            List<Evaluation> toutes = evaluationRepository.findAll();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalEvaluations", toutes.size());
            stats.put("enCours", toutes.stream().filter(e -> StatutEvaluation.EN_COURS.equals(e.getStatut())).count());
            stats.put("completees", toutes.stream().filter(e -> StatutEvaluation.COMPLETEE.equals(e.getStatut())).count());
            stats.put("enAttente", toutes.stream().filter(e -> StatutEvaluation.EN_ATTENTE_AVIS_MANAGER.equals(e.getStatut())).count());
            stats.put("rapportsGeneres", toutes.stream().filter(e -> StatutEvaluation.RAPPORT_GENERE.equals(e.getStatut())).count());
            
            // Calculer le score moyen
            double scoreMoyen = toutes.stream()
                .filter(e -> e.getScore() != null)
                .mapToInt(Evaluation::getScore)
                .average()
                .orElse(0.0);
            stats.put("scoreMoyen", scoreMoyen);
            
            return stats;
        } catch (Exception e) {
            logger.error("Erreur calcul statistiques", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
}
