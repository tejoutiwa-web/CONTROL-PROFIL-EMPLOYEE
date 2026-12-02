package com.rh.employee_profil_control;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class ProductiviteService {
    private static final Logger logger = LoggerFactory.getLogger(ProductiviteService.class);
    
    @Autowired
    private ProductiviteRepository productiviteRepository;
    
    /**
     * Enregistrer ou mettre à jour la productivité d'un employé
     */
    public Productivite enregistrerProductivite(Productivite productivite) {
        try {
            logger.info("Enregistrement productivité - Employé: {}, Mois: {}", 
                productivite.getNomEmploye(), productivite.getMoisAnnee());
            
            // Vérifier si une entrée existe déjà pour ce mois
            Optional<Productivite> existing = productiviteRepository
                .findByEmployeIdAndMoisAnnee(productivite.getEmployeId(), productivite.getMoisAnnee());
            
            if (existing.isPresent()) {
                // Mettre à jour l'entrée existante
                Productivite prod = existing.get();
                prod.setScoreProductivite(productivite.getScoreProductivite());
                prod.setNombreTachesCompletees(productivite.getNombreTachesCompletees());
                prod.setNombreTachesEnRetard(productivite.getNombreTachesEnRetard());
                prod.setScoreQualite(productivite.getScoreQualite());
                prod.setScoreRespectDelais(productivite.getScoreRespectDelais());
                prod.setNombreEvaluations(productivite.getNombreEvaluations());
                prod.setScoreMoyenEvaluation(productivite.getScoreMoyenEvaluation());
                prod.setNotes(productivite.getNotes());
                prod.setCommentairesRh(productivite.getCommentairesRh());
                prod.setStatut(productivite.getStatut());
                prod.setDateMiseAJour(new Date());
                
                Productivite updated = productiviteRepository.save(prod);
                logger.info("✓ Productivité mise à jour - ID: {}", updated.getId());
                return updated;
            } else {
                // Créer une nouvelle entrée
                productivite.setDateEnregistrement(new Date());
                Productivite saved = productiviteRepository.save(productivite);
                logger.info("✓ Productivité créée - ID: {}", saved.getId());
                return saved;
            }
        } catch (Exception e) {
            logger.error("Erreur enregistrement productivité", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer l'historique complet de productivité d'un employé
     */
    public List<Productivite> getHistoriqueEmploye(Long employeId) {
        try {
            logger.info("Récupération historique productivité - Employé ID: {}", employeId);
            List<Productivite> historique = productiviteRepository.findByEmployeIdOrderByMoisAnneeDesc(employeId);
            logger.info("✓ {} entrées trouvées", historique.size());
            return historique;
        } catch (Exception e) {
            logger.error("Erreur récupération historique", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer l'historique par nom d'employé
     */
    public List<Productivite> getHistoriqueParNom(String nomEmploye) {
        try {
            logger.info("Récupération historique - Employé: {}", nomEmploye);
            return productiviteRepository.findByNomEmployeOrderByMoisAnneeDesc(nomEmploye);
        } catch (Exception e) {
            logger.error("Erreur récupération historique par nom", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer la productivité pour un mois/année spécifique
     */
    public Optional<Productivite> getProductiviteMois(Long employeId, String moisAnnee) {
        return productiviteRepository.findByEmployeIdAndMoisAnnee(employeId, moisAnnee);
    }
    
    /**
     * Récupérer les productivités par poste
     */
    public List<Productivite> getProductiviteParPoste(String poste) {
        try {
            logger.info("Récupération productivité pour poste: {}", poste);
            return productiviteRepository.findByPoste(poste);
        } catch (Exception e) {
            logger.error("Erreur récupération productivité par poste", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer les employés avec score de productivité >= à un seuil
     */
    public List<Productivite> getEmployesParScore(Integer scoreMinimum) {
        try {
            logger.info("Récupération employés avec score >= {}", scoreMinimum);
            return productiviteRepository.findByScoreProductiviteGreaterThanEqual(scoreMinimum);
        } catch (Exception e) {
            logger.error("Erreur récupération par score", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer les employés avec tâches en retard
     */
    public List<Productivite> getEmployesAvecRetard() {
        try {
            logger.info("Récupération employés avec tâches en retard");
            return productiviteRepository.findByNombreTachesEnRetardGreaterThan(0);
        } catch (Exception e) {
            logger.error("Erreur récupération employés en retard", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer les productivités pour un mois donné (tous les employés)
     */
    public List<Productivite> getProductiviteeMois(String moisAnnee) {
        try {
            logger.info("Récupération productivité pour mois: {}", moisAnnee);
            return productiviteRepository.findByMoisAnnee(moisAnnee);
        } catch (Exception e) {
            logger.error("Erreur récupération productivité mois", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Supprimer une entrée de productivité
     */
    public void supprimerProductivite(Long id) {
        try {
            logger.info("Suppression productivité ID: {}", id);
            if (!productiviteRepository.existsById(id)) {
                throw new RuntimeException("Productivité non trouvée - ID: " + id);
            }
            productiviteRepository.deleteById(id);
            logger.info("✓ Productivité {} supprimée", id);
        } catch (Exception e) {
            logger.error("Erreur suppression productivité", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Calculer le score de productivité moyen pour un employé
     */
    public Double calculerMoyenneProductivite(Long employeId) {
        try {
            List<Productivite> historique = productiviteRepository.findByEmployeIdOrderByMoisAnneeDesc(employeId);
            if (historique.isEmpty()) return 0.0;
            
            return historique.stream()
                .mapToInt(Productivite::getScoreProductivite)
                .average()
                .orElse(0.0);
        } catch (Exception e) {
            logger.error("Erreur calcul moyenne productivité", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Obtenir les statistiques d'un employé
     */
    public Map<String, Object> getStatistiquesEmploye(Long employeId) {
        try {
            List<Productivite> historique = productiviteRepository.findByEmployeIdOrderByMoisAnneeDesc(employeId);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalEntrees", historique.size());
            stats.put("moyenneProductivite", calculerMoyenneProductivite(employeId));
            
            if (!historique.isEmpty()) {
                Productivite derniere = historique.get(0);
                stats.put("derniereEvaluation", derniere.getMoisAnnee());
                stats.put("dernierScore", derniere.getScoreProductivite());
            }
            
            if (historique.size() >= 2) {
                Productivite derniere = historique.get(0);
                Productivite precedente = historique.get(1);
                int progression = derniere.getScoreProductivite() - precedente.getScoreProductivite();
                stats.put("progression", progression);
            }
            
            return stats;
        } catch (Exception e) {
            logger.error("Erreur calcul statistiques", e);
            throw new RuntimeException("Erreur: " + e.getMessage());
        }
    }
}
