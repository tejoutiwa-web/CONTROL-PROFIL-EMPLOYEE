package com.rh.employee_profil_control;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.List;
import java.util.Optional;
import java.util.Date;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RapportService {
    private static final Logger logger = LoggerFactory.getLogger(RapportService.class);
    
    @Autowired
    private RapportDetailleRepository rapportRepository;
    
    @Autowired
    private EvaluationRepository evaluationRepository;
    
    @Autowired
    private GroqService groqService;
    
    @Autowired
    private PdfGenerationService pdfService;
    
    private ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Générer un rapport détaillé après l'avis du manager
     * C'est la fonction principale qui crée le rapport complet
     */
    public RapportDetaille genererRapportDetaille(Long evaluationId, String avisManager) {
        try {
            logger.info("Génération rapport détaillé pour évaluation ID: {}", evaluationId);
            
            // 1. Récupérer l'évaluation
            Evaluation evaluation = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + evaluationId));
            
            logger.info("Évaluation trouvée - Employé: {}, Score: {}", 
                evaluation.getNomEmploye(), evaluation.getScore());
            
            // 2. Créer le rapport détaillé
            RapportDetaille rapport = new RapportDetaille();
            rapport.setEvaluationId(evaluationId);
            rapport.setNomEmploye(evaluation.getNomEmploye());
            rapport.setPoste(evaluation.getPoste());
            rapport.setDomaine(evaluation.getPoste()); // Utiliser le poste comme domaine
            rapport.setScoreTotal(evaluation.getScore());
            rapport.setAvisManager(avisManager);
            rapport.setVerdict(evaluerVerdict(evaluation.getScore()));
            rapport.setTypeEvaluation(evaluation.getTypeQuestions());
            rapport.setDateGeneration(new Date());
            rapport.setDateAvisManager(new Date());
            
            // 3. Parser et analyser les résultats des questions
            analyserResultatsQuestions(evaluation, rapport);
            
            // 4. Générer les analyses par IA
            genererAnalysesIA(evaluation, rapport);
            
            // 5. Générer les conseils et améliorations
            genererConseils(rapport);
            
            // 6. Générer le PDF
            byte[] pdfBytes = pdfService.genererRapportPDF(evaluation, rapport);
            rapport.setRapportPdf(pdfBytes);
            logger.info("✓ PDF généré avec succès - Taille: {} bytes", pdfBytes.length);
            
            // 7. Sauvegarder le rapport
            RapportDetaille rapportSauve = rapportRepository.save(rapport);
            
            // 8. Mettre à jour l'évaluation avec la référence au rapport
            evaluation.setRapportDetailleId(rapportSauve.getId());
            evaluation.setDateAvisManager(new Date());
            evaluationRepository.save(evaluation);
            
            logger.info("✓ Rapport détaillé généré - ID: {}", rapportSauve.getId());
            return rapportSauve;
            
        } catch (Exception e) {
            logger.error("Erreur génération rapport", e);
            throw new RuntimeException("Erreur génération rapport: " + e.getMessage());
        }
    }
    
    /**
     * Analyser les résultats des questions
     */
    private void analyserResultatsQuestions(Evaluation evaluation, RapportDetaille rapport) {
        try {
            logger.info("Analyse des résultats des questions");
            
            // Parser les questions JSON
            List<Map<String, Object>> questions = objectMapper.readValue(
                evaluation.getQuestionsJson(),
                new TypeReference<List<Map<String, Object>>>() {}
            );
            
            rapport.setNombreQuestions(questions.size());
            
            // Analyser les réponses correctes (cette logique dépend de vos données)
            // Pour maintenant, on peut supposer que le score représente le % de réponses correctes
            int nombreCorrect = (evaluation.getScore() * questions.size()) / 100;
            rapport.setNombreReponsesCorrectes(nombreCorrect);
            
            // Créer un résumé JSON des résultats
            Map<String, Object> resultats = new java.util.HashMap<>();
            resultats.put("totalQuestions", questions.size());
            resultats.put("reussites", nombreCorrect);
            resultats.put("pourcentageReussite", evaluation.getScore());
            resultats.put("nombreEchecs", questions.size() - nombreCorrect);
            
            rapport.setResultats(objectMapper.writeValueAsString(resultats));
            
            // Créer les remarques basées sur le score
            rapport.setRemarques(genererRemarques(evaluation.getScore(), nombreCorrect, questions.size()));
            
        } catch (Exception e) {
            logger.warn("Impossible de parser les questions JSON: {}", e.getMessage());
            rapport.setNombreQuestions(0);
            rapport.setNombreReponsesCorrectes(0);
            rapport.setRemarques("Évaluation complétée avec succès.");
        }
    }
    
    /**
     * Générer les remarques basées sur le score
     */
    private String genererRemarques(Integer score, int correctes, int total) {
        StringBuilder remarques = new StringBuilder();
        remarques.append("Performance générale: ").append(score).append("%\n");
        remarques.append("Réponses correctes: ").append(correctes).append("/").append(total).append("\n\n");
        
        if (score >= 80) {
            remarques.append("Excellent résultat! L'employé démontre une excellente maîtrise des compétences évaluées. ");
            remarques.append("Les connaissances sont solides et les réponses reflètent une bonne compréhension.");
        } else if (score >= 60) {
            remarques.append("Bon résultat. L'employé montre une compréhension satisfaisante des domaines évalués. ");
            remarques.append("Il y a quelques domaines qui pourraient être améliorés avec une formation additionnelle.");
        } else if (score >= 40) {
            remarques.append("Résultat moyen. L'employé a besoin d'amélioration dans plusieurs domaines. ");
            remarques.append("Une formation ciblée sur les compétences déficientes est recommandée.");
        } else {
            remarques.append("Les résultats indiquent des lacunes importantes dans les compétences évaluées. ");
            remarques.append("Un plan de formation intensif est fortement recommandé.");
        }
        
        return remarques.toString();
    }
    
    /**
     * Générer les analyses via IA (Groq)
     */
    private void genererAnalysesIA(Evaluation evaluation, RapportDetaille rapport) {
        try {
            // Note: Cette partie utiliserait Groq pour générer plus de contenu
            // Pour l'instant, on génère du contenu synthétique
            rapport.setPointsForts(genererPointsForts(evaluation));
            rapport.setPointsFaibles(genererPointsFaibles(evaluation));
            rapport.setRecommendations(genererRecommandations(evaluation));
            
        } catch (Exception e) {
            logger.warn("Erreur génération analyses IA: {}", e.getMessage());
        }
    }
    
    /**
     * Générer les points forts
     */
    private String genererPointsForts(Evaluation evaluation) {
        StringBuilder points = new StringBuilder();
        
        if (evaluation.getScore() >= 75) {
            points.append("• Excellente maîtrise des concepts fondamentaux\n");
            points.append("• Approche méthodique et réfléchie\n");
            points.append("• Capacité à résoudre les problèmes complexes\n");
        } else if (evaluation.getScore() >= 50) {
            points.append("• Compréhension solide des concepts de base\n");
            points.append("• Bonne attitude d'apprentissage\n");
            points.append("• Communication claire\n");
        } else {
            points.append("• Volonté d'apprendre et de s'améliorer\n");
            points.append("• Potentiel de développement\n");
        }
        
        return points.toString();
    }
    
    /**
     * Générer les points faibles
     */
    private String genererPointsFaibles(Evaluation evaluation) {
        StringBuilder points = new StringBuilder();
        
        if (evaluation.getScore() < 50) {
            points.append("• Compréhension insuffisante des concepts clés\n");
            points.append("• Lacunes dans les compétences techniques\n");
            points.append("• Difficultés avec les problèmes complexes\n");
            points.append("• Besoin de renforcement en formation\n");
        } else if (evaluation.getScore() < 75) {
            points.append("• Quelques domaines nécessitent une amélioration\n");
            points.append("• Opportunités de développement identifiées\n");
            points.append("• Besoin de pratique supplémentaire\n");
        } else {
            points.append("• Peu de domaines à améliorer\n");
            points.append("• Quelques points mineurs à affiner\n");
        }
        
        return points.toString();
    }
    
    /**
     * Générer les recommandations
     */
    private String genererRecommandations(Evaluation evaluation) {
        StringBuilder recs = new StringBuilder();
        
        if (evaluation.getScore() < 50) {
            recs.append("1. Mettre en place un plan de formation intensif (3-6 mois)\n");
            recs.append("2. Assigner un mentor pour l'accompagnement\n");
            recs.append("3. Évaluation de suivi tous les mois\n");
            recs.append("4. Focus sur les compétences fondamentales\n");
        } else if (evaluation.getScore() < 75) {
            recs.append("1. Formation continue dans les domaines faibles\n");
            recs.append("2. Projets pratiques pour renforcer les compétences\n");
            recs.append("3. Feedback régulier du manager\n");
            recs.append("4. Réévaluation dans 3-4 mois\n");
        } else {
            recs.append("1. Maintenir le niveau de performance\n");
            recs.append("2. Envisager des responsabilités additionnelles\n");
            recs.append("3. Formation en leadership si applicable\n");
            recs.append("4. Réévaluation annuelle\n");
        }
        
        return recs.toString();
    }
    
    /**
     * Générer les conseils et améliorations futures
     */
    private void genererConseils(RapportDetaille rapport) {
        StringBuilder conseils = new StringBuilder();
        
        conseils.append("Conseils pour l'employé:\n");
        conseils.append("• Fixez-vous des objectifs clairs pour l'amélioration continue\n");
        conseils.append("• Participez à des formations ou webinaires dans votre domaine\n");
        conseils.append("• Cherchez des opportunités de mentorat\n");
        conseils.append("• Demandez des retours régulièrement à votre manager\n");
        conseils.append("• Engagez-vous dans des projets qui vous mettent au défi\n");
        
        rapport.setConseils(conseils.toString());
        
        StringBuilder ameliorations = new StringBuilder();
        ameliorations.append("Pistes d'amélioration futures:\n");
        ameliorations.append("• Certification professionnelle pertinente à votre domaine\n");
        ameliorations.append("• Projets internes pour appliquer les apprentissages\n");
        ameliorations.append("• Partage de connaissances avec l'équipe\n");
        ameliorations.append("• Programme de développement personnel adapté\n");
        
        rapport.setAmeliorationsFutures(ameliorations.toString());
    }
    
    /**
     * Évaluer le verdict basé sur le score
     */
    private String evaluerVerdict(Integer score) {
        if (score >= 80) return "EXCELLENT";
        if (score >= 65) return "BON";
        if (score >= 50) return "SATISFAISANT";
        if (score >= 35) return "À AMÉLIORER";
        return "INSUFFISANT";
    }
    
    /**
     * Récupérer un rapport par ID
     */
    public Optional<RapportDetaille> getRapportById(Long id) {
        return rapportRepository.findById(id);
    }
    
    /**
     * Récupérer le rapport d'une évaluation
     */
    public Optional<RapportDetaille> getRapportEvaluation(Long evaluationId) {
        return rapportRepository.findByEvaluationId(evaluationId);
    }
    
    /**
     * Récupérer tous les rapports d'un employé
     */
    public List<RapportDetaille> getRapportsEmploye(String nomEmploye) {
        try {
            logger.info("Récupération rapports pour employé: {}", nomEmploye);
            return rapportRepository.findByNomEmploye(nomEmploye);
        } catch (Exception e) {
            logger.error("Erreur récupération rapports", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer tous les rapports
     */
    public List<RapportDetaille> getTousLesRapports() {
        try {
            logger.info("Récupération de tous les rapports");
            return rapportRepository.findAll();
        } catch (Exception e) {
            logger.error("Erreur récupération tous les rapports", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Supprimer un rapport
     */
    public void supprimerRapport(Long id) {
        try {
            logger.info("Suppression rapport ID: {}", id);
            if (!rapportRepository.existsById(id)) {
                throw new RuntimeException("Rapport non trouvé - ID: " + id);
            }
            rapportRepository.deleteById(id);
            logger.info("✓ Rapport {} supprimé", id);
        } catch (Exception e) {
            logger.error("Erreur suppression rapport", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
}
