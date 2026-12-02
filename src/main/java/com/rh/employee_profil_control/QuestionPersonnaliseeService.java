package com.rh.employee_profil_control;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Optional;
import java.util.Date;

@Service
public class QuestionPersonnaliseeService {
    private static final Logger logger = LoggerFactory.getLogger(QuestionPersonnaliseeService.class);
    
    @Autowired
    private QuestionPersonnaliseeRepository questionRepository;
    
    /**
     * Créer une nouvelle question personnalisée
     */
    public QuestionPersonnalisee creerQuestion(QuestionPersonnalisee question) {
        try {
            logger.info("Création question - Poste: {}, Domaine: {}", question.getPoste(), question.getDomaine());
            question.setDateCreation(new Date());
            question.setEstActive(true);
            QuestionPersonnalisee saved = questionRepository.save(question);
            logger.info("✓ Question créée avec ID: {}", saved.getId());
            return saved;
        } catch (Exception e) {
            logger.error("Erreur création question", e);
            throw new RuntimeException("Erreur lors de la création de la question: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer toutes les questions pour un poste
     */
    public List<QuestionPersonnalisee> getQuestionsParPoste(String poste) {
        try {
            logger.info("Récupération questions pour poste: {}", poste);
            List<QuestionPersonnalisee> questions = questionRepository.findByPosteAndEstActive(poste, true);
            logger.info("✓ {} questions trouvées", questions.size());
            return questions;
        } catch (Exception e) {
            logger.error("Erreur récupération questions", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer toutes les questions pour un domaine
     */
    public List<QuestionPersonnalisee> getQuestionsParDomaine(String domaine) {
        try {
            logger.info("Récupération questions pour domaine: {}", domaine);
            return questionRepository.findByDomaineAndEstActive(domaine, true);
        } catch (Exception e) {
            logger.error("Erreur récupération questions par domaine", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer toutes les questions actives
     */
    public List<QuestionPersonnalisee> getToutesQuestionsActives() {
        try {
            logger.info("Récupération de toutes les questions actives");
            return questionRepository.findByEstActiveTrue();
        } catch (Exception e) {
            logger.error("Erreur récupération toutes les questions", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer une question par ID
     */
    public Optional<QuestionPersonnalisee> getQuestionById(Long id) {
        return questionRepository.findById(id);
    }
    
    /**
     * Mettre à jour une question
     */
    public QuestionPersonnalisee updateQuestion(Long id, QuestionPersonnalisee questionDetails) {
        try {
            logger.info("Mise à jour question ID: {}", id);
            QuestionPersonnalisee question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question non trouvée - ID: " + id));
            
            if (questionDetails.getQuestion() != null) question.setQuestion(questionDetails.getQuestion());
            if (questionDetails.getChoixA() != null) question.setChoixA(questionDetails.getChoixA());
            if (questionDetails.getChoixB() != null) question.setChoixB(questionDetails.getChoixB());
            if (questionDetails.getChoixC() != null) question.setChoixC(questionDetails.getChoixC());
            if (questionDetails.getChoixD() != null) question.setChoixD(questionDetails.getChoixD());
            if (questionDetails.getBonneReponse() != null) question.setBonneReponse(questionDetails.getBonneReponse());
            if (questionDetails.getPoste() != null) question.setPoste(questionDetails.getPoste());
            if (questionDetails.getDomaine() != null) question.setDomaine(questionDetails.getDomaine());
            
            question.setDateModification(new Date());
            QuestionPersonnalisee updated = questionRepository.save(question);
            logger.info("✓ Question {} mise à jour", id);
            return updated;
        } catch (Exception e) {
            logger.error("Erreur mise à jour question", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Désactiver une question (soft delete)
     */
    public void desactiverQuestion(Long id) {
        try {
            logger.info("Désactivation question ID: {}", id);
            QuestionPersonnalisee question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question non trouvée - ID: " + id));
            question.setEstActive(false);
            question.setDateModification(new Date());
            questionRepository.save(question);
            logger.info("✓ Question {} désactivée", id);
        } catch (Exception e) {
            logger.error("Erreur désactivation question", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Supprimer définitivement une question
     */
    public void supprimerQuestion(Long id) {
        try {
            logger.info("Suppression définitive question ID: {}", id);
            if (!questionRepository.existsById(id)) {
                throw new RuntimeException("Question non trouvée - ID: " + id);
            }
            questionRepository.deleteById(id);
            logger.info("✓ Question {} supprimée", id);
        } catch (Exception e) {
            logger.error("Erreur suppression question", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Compter les questions pour un poste
     */
    public long countQuestionsParPoste(String poste) {
        return questionRepository.countByPosteAndEstActive(poste, true);
    }
    
    /**
     * Récupérer les questions créées par un RH
     */
    public List<QuestionPersonnalisee> getQuestionsParRH(String rhId) {
        try {
            logger.info("Récupération questions créées par RH: {}", rhId);
            return questionRepository.findByCreePar(rhId);
        } catch (Exception e) {
            logger.error("Erreur récupération questions RH", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
}
