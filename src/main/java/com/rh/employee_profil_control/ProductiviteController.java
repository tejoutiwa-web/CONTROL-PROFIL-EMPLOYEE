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
@RequestMapping("/api/productivite")
@CrossOrigin(origins = "*")
public class ProductiviteController {
    private static final Logger logger = LoggerFactory.getLogger(ProductiviteController.class);
    
    @Autowired
    private ProductiviteService productiviteService;
    
    /**
     * POST: Enregistrer ou mettre à jour la productivité
     * Frontend: axios.post('http://localhost:8080/api/productivite', {
     *   employeId: 1,
     *   nomEmploye: "John Doe",
     *   poste: "Java Developer",
     *   moisAnnee: "2024-04",
     *   scoreProductivite: 85,
     *   nombreTachesCompletees: 12,
     *   nombreTachesEnRetard: 1,
     *   scoreQualite: 90,
     *   scoreRespectDelais: 80,
     *   nombreEvaluations: 2,
     *   scoreMoyenEvaluation: 82.5
     * })
     */
    @PostMapping
    public ResponseEntity<?> enregistrerProductivite(@RequestBody Productivite productivite) {
        try {
            logger.info("Enregistrement productivité - Employé: {}, Mois: {}", 
                productivite.getNomEmploye(), productivite.getMoisAnnee());
            
            Productivite saved = productiviteService.enregistrerProductivite(productivite);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Productivité enregistrée avec succès");
            response.put("id", saved.getId());
            response.put("nomEmploye", saved.getNomEmploye());
            response.put("moisAnnee", saved.getMoisAnnee());
            response.put("scoreProductivite", saved.getScoreProductivite());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur enregistrement productivité", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer l'historique complet d'un employé
     * Frontend: axios.get('http://localhost:8080/api/productivite/historique/1')
     */
    @GetMapping("/historique/{employeId}")
    public ResponseEntity<?> getHistoriqueEmploye(@PathVariable Long employeId) {
        try {
            logger.info("Récupération historique - Employé ID: {}", employeId);
            List<Productivite> historique = productiviteService.getHistoriqueEmploye(employeId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("employeId", employeId);
            response.put("nombre", historique.size());
            response.put("historique", historique);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération historique", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer l'historique par nom d'employé
     * Frontend: axios.get('http://localhost:8080/api/productivite/historique/nom/John%20Doe')
     */
    @GetMapping("/historique/nom/{nomEmploye}")
    public ResponseEntity<?> getHistoriqueParNom(@PathVariable String nomEmploye) {
        try {
            logger.info("Récupération historique - Employé: {}", nomEmploye);
            List<Productivite> historique = productiviteService.getHistoriqueParNom(nomEmploye);
            
            Map<String, Object> response = new HashMap<>();
            response.put("nomEmploye", nomEmploye);
            response.put("nombre", historique.size());
            response.put("historique", historique);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération historique par nom", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer la productivité pour un mois/année spécifique
     * Frontend: axios.get('http://localhost:8080/api/productivite/mois/1/2024-04')
     */
    @GetMapping("/mois/{employeId}/{moisAnnee}")
    public ResponseEntity<?> getProductiviteMois(@PathVariable Long employeId, @PathVariable String moisAnnee) {
        try {
            logger.info("Récupération productivité - Employé: {}, Mois: {}", employeId, moisAnnee);
            var productivite = productiviteService.getProductiviteMois(employeId, moisAnnee);
            
            if (productivite.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(productivite.get());
        } catch (Exception e) {
            logger.error("Erreur récupération productivité", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer les productivités par poste
     * Frontend: axios.get('http://localhost:8080/api/productivite/poste/Java%20Developer')
     */
    @GetMapping("/poste/{poste}")
    public ResponseEntity<?> getProductiviteParPoste(@PathVariable String poste) {
        try {
            logger.info("Récupération productivité pour poste: {}", poste);
            List<Productivite> productivites = productiviteService.getProductiviteParPoste(poste);
            
            Map<String, Object> response = new HashMap<>();
            response.put("poste", poste);
            response.put("nombre", productivites.size());
            response.put("productivites", productivites);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération productivité par poste", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer les employés avec score >= seuil
     * Frontend: axios.get('http://localhost:8080/api/productivite/score/80')
     */
    @GetMapping("/score/{scoreMinimum}")
    public ResponseEntity<?> getEmployesParScore(@PathVariable Integer scoreMinimum) {
        try {
            logger.info("Récupération employés avec score >= {}", scoreMinimum);
            List<Productivite> employes = productiviteService.getEmployesParScore(scoreMinimum);
            
            Map<String, Object> response = new HashMap<>();
            response.put("scoreMinimum", scoreMinimum);
            response.put("nombre", employes.size());
            response.put("employes", employes);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération par score", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer les employés avec tâches en retard
     * Frontend: axios.get('http://localhost:8080/api/productivite/en-retard')
     */
    @GetMapping("/en-retard")
    public ResponseEntity<?> getEmployesAvecRetard() {
        try {
            logger.info("Récupération employés avec tâches en retard");
            List<Productivite> employes = productiviteService.getEmployesAvecRetard();
            
            Map<String, Object> response = new HashMap<>();
            response.put("nombre", employes.size());
            response.put("employes", employes);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération employés en retard", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer les productivités pour un mois donné (tous employés)
     * Frontend: axios.get('http://localhost:8080/api/productivite/mois-global/2024-04')
     */
    @GetMapping("/mois-global/{moisAnnee}")
    public ResponseEntity<?> getProductiviteMoisGlobal(@PathVariable String moisAnnee) {
        try {
            logger.info("Récupération productivité pour mois: {}", moisAnnee);
            List<Productivite> productivites = productiviteService.getProductiviteeMois(moisAnnee);
            
            Map<String, Object> response = new HashMap<>();
            response.put("moisAnnee", moisAnnee);
            response.put("nombre", productivites.size());
            response.put("productivites", productivites);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération productivité mois", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer les statistiques d'un employé
     * Frontend: axios.get('http://localhost:8080/api/productivite/stats/1')
     */
    @GetMapping("/stats/{employeId}")
    public ResponseEntity<?> getStatistiques(@PathVariable Long employeId) {
        try {
            logger.info("Récupération statistiques - Employé ID: {}", employeId);
            Map<String, Object> stats = productiviteService.getStatistiquesEmploye(employeId);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            logger.error("Erreur récupération statistiques", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * DELETE: Supprimer une entrée de productivité
     * Frontend: axios.delete('http://localhost:8080/api/productivite/1')
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerProductivite(@PathVariable Long id) {
        try {
            logger.info("Suppression productivité ID: {}", id);
            productiviteService.supprimerProductivite(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Productivité supprimée avec succès");
            response.put("id", id.toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur suppression productivité", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
}
