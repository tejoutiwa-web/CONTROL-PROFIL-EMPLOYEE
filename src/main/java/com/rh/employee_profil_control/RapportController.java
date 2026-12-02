package com.rh.employee_profil_control;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/rapports")
@CrossOrigin(origins = "*")
public class RapportController {
    private static final Logger logger = LoggerFactory.getLogger(RapportController.class);
    
    @Autowired
    private RapportService rapportService;
    
    /**
     * POST: Générer un rapport détaillé après l'avis du manager
     * Frontend: axios.post('http://localhost:8080/api/rapports/generer', {
     *   evaluationId: 1,
     *   avisManager: "Excellent candidat..."
     * })
     */
    @PostMapping("/generer")
    public ResponseEntity<?> genererRapport(@RequestBody Map<String, Object> payload) {
        try {
            Long evaluationId = ((Number) payload.get("evaluationId")).longValue();
            String avisManager = (String) payload.get("avisManager");
            
            logger.info("Génération rapport - Évaluation ID: {}", evaluationId);
            
            RapportDetaille rapport = rapportService.genererRapportDetaille(evaluationId, avisManager);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Rapport détaillé généré avec succès");
            response.put("rapportId", rapport.getId());
            response.put("nomEmploye", rapport.getNomEmploye());
            response.put("poste", rapport.getPoste());
            response.put("score", rapport.getScoreTotal());
            response.put("verdict", rapport.getVerdict());
            response.put("dateGeneration", rapport.getDateGeneration());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur génération rapport", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer un rapport par ID
     * Frontend: axios.get('http://localhost:8080/api/rapports/1')
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getRapportById(@PathVariable Long id) {
        try {
            logger.info("Récupération rapport ID: {}", id);
            var rapport = rapportService.getRapportById(id);
            
            if (rapport.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(rapport.get());
        } catch (Exception e) {
            logger.error("Erreur récupération rapport", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer le rapport d'une évaluation
     * Frontend: axios.get('http://localhost:8080/api/rapports/evaluation/1')
     */
    @GetMapping("/evaluation/{evaluationId}")
    public ResponseEntity<?> getRapportEvaluation(@PathVariable Long evaluationId) {
        try {
            logger.info("Récupération rapport pour évaluation ID: {}", evaluationId);
            var rapport = rapportService.getRapportEvaluation(evaluationId);
            
            if (rapport.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(rapport.get());
        } catch (Exception e) {
            logger.error("Erreur récupération rapport", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer tous les rapports d'un employé
     * Frontend: axios.get('http://localhost:8080/api/rapports/employe/John%20Doe')
     */
    @GetMapping("/employe/{nomEmploye}")
    public ResponseEntity<?> getRapportsEmploye(@PathVariable String nomEmploye) {
        try {
            logger.info("Récupération rapports pour employé: {}", nomEmploye);
            List<RapportDetaille> rapports = rapportService.getRapportsEmploye(nomEmploye);
            
            Map<String, Object> response = new HashMap<>();
            response.put("nomEmploye", nomEmploye);
            response.put("nombre", rapports.size());
            response.put("rapports", rapports);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération rapports", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer tous les rapports générés
     * Frontend: axios.get('http://localhost:8080/api/rapports/tous')
     */
    @GetMapping("/tous")
    public ResponseEntity<?> getTousLesRapports() {
        try {
            logger.info("Récupération de tous les rapports");
            List<RapportDetaille> rapports = rapportService.getTousLesRapports();
            
            Map<String, Object> response = new HashMap<>();
            response.put("nombre", rapports.size());
            response.put("rapports", rapports);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur récupération rapports", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Télécharger le rapport en PDF
     * Frontend: axios.get('http://localhost:8080/api/rapports/1/pdf', { responseType: 'blob' })
     */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<?> telechargerRapportPdf(@PathVariable Long id) {
        try {
            logger.info("Téléchargement rapport PDF ID: {}", id);
            var rapport = rapportService.getRapportById(id);
            
            if (rapport.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            RapportDetaille r = rapport.get();
            if (r.getRapportPdf() == null || r.getRapportPdf().length == 0) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                    put("erreur", "PDF non disponible pour ce rapport");
                }});
            }
            
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"rapport_" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(r.getRapportPdf());
                
        } catch (Exception e) {
            logger.error("Erreur téléchargement PDF", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * GET: Récupérer le détail complet d'un rapport (avec analyses)
     * Frontend: axios.get('http://localhost:8080/api/rapports/1/details')
     */
    @GetMapping("/{id}/details")
    public ResponseEntity<?> getDetailRapport(@PathVariable Long id) {
        try {
            logger.info("Récupération détails rapport ID: {}", id);
            var rapport = rapportService.getRapportById(id);
            
            if (rapport.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            RapportDetaille r = rapport.get();
            Map<String, Object> details = new HashMap<>();
            details.put("id", r.getId());
            details.put("nomEmploye", r.getNomEmploye());
            details.put("poste", r.getPoste());
            details.put("domaine", r.getDomaine());
            details.put("score", r.getScoreTotal());
            details.put("verdict", r.getVerdict());
            details.put("remarques", r.getRemarques());
            details.put("pointsForts", r.getPointsForts());
            details.put("pointsFaibles", r.getPointsFaibles());
            details.put("conseils", r.getConseils());
            details.put("ameliorations", r.getAmeliorationsFutures());
            details.put("recommendations", r.getRecommendations());
            details.put("avisManager", r.getAvisManager());
            details.put("dateGeneration", r.getDateGeneration());
            details.put("dateAvisManager", r.getDateAvisManager());
            
            return ResponseEntity.ok(details);
        } catch (Exception e) {
            logger.error("Erreur récupération détails", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * DELETE: Supprimer un rapport
     * Frontend: axios.delete('http://localhost:8080/api/rapports/1')
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerRapport(@PathVariable Long id) {
        try {
            logger.info("Suppression rapport ID: {}", id);
            rapportService.supprimerRapport(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Rapport supprimé avec succès");
            response.put("id", id.toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur suppression rapport", e);
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
}
