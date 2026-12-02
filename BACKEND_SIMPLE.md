# 🔧 Backend - Endpoints Simples (Version Minimale)

Ces endpoints simples permettent au frontend de fonctionner immédiatement **sans avoir besoin de tous les détails**.

## 1. Controller - EvaluationController.java (SIMPLE)

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluations")
@CrossOrigin(origins = "*")
public class EvaluationController {
    
    @Autowired
    private EvaluationRepository evaluationRepository;
    
    /**
     * Récupérer toutes les évaluations
     */
    @GetMapping("/toutes")
    public ResponseEntity<?> getToutesEvaluations() {
        try {
            return ResponseEntity.ok(evaluationRepository.findAll());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Sauvegarder une nouvelle évaluation (ENDPOINT EXISTANT)
     */
    @PostMapping("/sauvegarder")
    public ResponseEntity<?> sauvegarderEvaluation(@RequestBody Map<String, Object> payload) {
        try {
            Evaluation eval = new Evaluation();
            eval.setNomEmploye((String) payload.get("nomEmploye"));
            eval.setPoste((String) payload.get("poste"));
            eval.setScore(((Number) payload.get("score")).intValue());
            eval.setVerdict((String) payload.get("verdict"));
            eval.setCommentaire((String) payload.get("commentaire"));
            eval.setQuestionsJson((String) payload.get("questionsJson"));
            eval.setStatut(StatutEvaluation.TERMINE);
            eval.setDateCreation(new Date());
            
            Evaluation saved = evaluationRepository.save(eval);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * NOUVEAU: Mettre à jour une évaluation (PUT)
     * Utilisé pour envoyer au manager ou au RH
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> mettreAJourEvaluation(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        try {
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée"));
            
            // Mettre à jour le statut si fourni
            if (updates.containsKey("statut")) {
                eval.setStatut(StatutEvaluation.valueOf((String) updates.get("statut")));
            }
            
            // Mettre à jour l'avis du manager si fourni
            if (updates.containsKey("avisManager")) {
                eval.setAvisManager((String) updates.get("avisManager"));
            }
            
            // Mettre à jour la date du rapport si fourni
            if (updates.containsKey("dateRapport")) {
                eval.setDateRapport(new Date());
            }
            
            // Mettre à jour le manager ID si fourni
            if (updates.containsKey("managerId")) {
                // Vous pouvez ajouter une colonne managerId si nécessaire
                // eval.setManagerId((String) updates.get("managerId"));
            }
            
            evaluationRepository.save(eval);
            return ResponseEntity.ok(eval);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }
}
```

## 2. Enum - StatutEvaluation.java

```java
public enum StatutEvaluation {
    EN_ATTENTE,                // RH a envoyé au Manager
    EN_ATTENTE_GENERATION,     // Manager a envoyé au RH, rapport pas encore généré
    RAPPORT_GENERE,            // Rapport généré
    TERMINE,                   // Évaluation terminée
    ENVOYE_MANAGER
}
```

## 3. Entité - Evaluation.java (MISE À JOUR MINIMALE)

```java
import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "evaluations")
public class Evaluation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "nom_employe")
    private String nomEmploye;
    
    @Column(name = "poste")
    private String poste;
    
    @Column(name = "score")
    private Integer score;
    
    @Column(name = "verdict", length = 500)
    private String verdict;
    
    @Column(name = "commentaire", length = 2000)
    private String commentaire;
    
    // ✨ NOUVEAU
    @Column(name = "avis_manager", length = 2000, nullable = true)
    private String avisManager;
    
    @Column(name = "questions_json", columnDefinition = "LONGTEXT")
    private String questionsJson;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", length = 50)
    private StatutEvaluation statut;
    
    // ✨ NOUVEAU
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_rapport", nullable = true)
    private Date dateRapport;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_creation")
    private Date dateCreation;
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getNomEmploye() { return nomEmploye; }
    public void setNomEmploye(String nomEmploye) { this.nomEmploye = nomEmploye; }
    
    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }
    
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    
    public String getVerdict() { return verdict; }
    public void setVerdict(String verdict) { this.verdict = verdict; }
    
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    
    public String getAvisManager() { return avisManager; }
    public void setAvisManager(String avisManager) { this.avisManager = avisManager; }
    
    public String getQuestionsJson() { return questionsJson; }
    public void setQuestionsJson(String questionsJson) { this.questionsJson = questionsJson; }
    
    public StatutEvaluation getStatut() { return statut; }
    public void setStatut(StatutEvaluation statut) { this.statut = statut; }
    
    public Date getDateRapport() { return dateRapport; }
    public void setDateRapport(Date dateRapport) { this.dateRapport = dateRapport; }
    
    public Date getDateCreation() { return dateCreation; }
    public void setDateCreation(Date dateCreation) { this.dateCreation = dateCreation; }
}
```

## 4. Migration BD (Liquibase ou SQL)

```sql
-- Ajouter les colonnes manquantes si elles n'existent pas
ALTER TABLE evaluations ADD COLUMN avis_manager VARCHAR(2000) NULL;
ALTER TABLE evaluations ADD COLUMN date_rapport TIMESTAMP NULL;
ALTER TABLE evaluations ADD COLUMN statut VARCHAR(50) DEFAULT 'TERMINE';

-- Index
CREATE INDEX idx_eval_statut ON evaluations(statut);
```

## 5. Repository - EvaluationRepository.java

```java
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
}
```

## ✅ Endpoints Disponibles Maintenant

| Endpoint | Méthode | Description |
|----------|---------|-------------|
| `/api/evaluations/toutes` | GET | Récupérer toutes les évaluations |
| `/api/evaluations/sauvegarder` | POST | Sauvegarder une nouvelle évaluation |
| `/api/evaluations/{id}` | PUT | ✨ NOUVEAU Mettre à jour statut/avis |

## 🔄 Workflow Minimal Fonctionnel

### Étape 1: RH crée & envoie au Manager
```javascript
// Frontend
await axios.put('http://localhost:8080/api/evaluations/{id}', {
  statut: 'EN_ATTENTE',
  managerId: 2
});

// Backend met à jour le statut
```

### Étape 2: Manager commente & envoie au RH
```javascript
// Frontend
await axios.put('http://localhost:8080/api/evaluations/{id}', {
  avisManager: 'Très bon candidat',
  statut: 'EN_ATTENTE_GENERATION'
});

// Backend met à jour avisManager et statut
```

### Étape 3: RH valide
```javascript
// Frontend
await axios.put('http://localhost:8080/api/evaluations/{id}', {
  statut: 'RAPPORT_GENERE',
  dateRapport: new Date()
});

// Backend met à jour le statut à RAPPORT_GENERE
```

## 🧪 Tester avec cURL

```bash
# Mettre à jour le statut à EN_ATTENTE
curl -X PUT http://localhost:8080/api/evaluations/1 \
  -H "Content-Type: application/json" \
  -d '{
    "statut": "EN_ATTENTE",
    "managerId": "2"
  }'

# Mettre à jour l'avis manager
curl -X PUT http://localhost:8080/api/evaluations/1 \
  -H "Content-Type: application/json" \
  -d '{
    "avisManager": "Excellent candidat",
    "statut": "EN_ATTENTE_GENERATION"
  }'

# Générer le rapport
curl -X PUT http://localhost:8080/api/evaluations/1 \
  -H "Content-Type: application/json" \
  -d '{
    "statut": "RAPPORT_GENERE",
    "dateRapport": "'$(date -u +'%Y-%m-%dT%H:%M:%SZ')'"
  }'

# Récupérer toutes les évaluations
curl -X GET http://localhost:8080/api/evaluations/toutes
```

## 📝 Note Important

Cet endpoint PUT minimal suffit pour que le frontend fonctionne. Les endpoints plus complexes (PDF, email, etc.) peuvent être implémentés plus tard sans casser le workflow existant.

## ⏭️ Prochaines Étapes (Optionnel)

Quand vous êtes prêt, vous pouvez ajouter :
- Endpoints pour la génération PDF (voir BACKEND_ENDPOINTS_COMPLETS.md)
- Partage par email
- Plus de sécurité/validation

Pour maintenant, cet endpoint PUT minimal est suffisant ! 🚀
