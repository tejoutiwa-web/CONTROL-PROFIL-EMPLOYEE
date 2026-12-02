# Backend - Endpoints Exacts pour le Frontend

Copie/colle ce code exactement dans ton backend pour que ça fonctionne !

## 1. Ajouter à EvaluationController.java

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/evaluations")
@CrossOrigin(origins = "*")
public class EvaluationController {
    
    @Autowired
    private EvaluationRepository evaluationRepository;
    
    /**
     * GET: Récupérer toutes les évaluations
     * Frontend: axios.get('http://localhost:8080/api/evaluations/toutes')
     */
    @GetMapping("/toutes")
    public ResponseEntity<?> getToutesEvaluations() {
        try {
            return ResponseEntity.ok(evaluationRepository.findAll());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * POST: Sauvegarder une nouvelle évaluation
     * Frontend: axios.post('http://localhost:8080/api/evaluations/sauvegarder', {...})
     * (Cet endpoint devrait déjà exister)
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
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", e.getMessage());
            }});
        }
    }
    
    /**
     * PUT: Mettre à jour une évaluation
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
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée - ID: " + id));
            
            // Mettre à jour le statut si fourni
            if (updates.containsKey("statut")) {
                String statut = (String) updates.get("statut");
                eval.setStatut(StatutEvaluation.valueOf(statut));
            }
            
            // Mettre à jour l'avis du manager si fourni
            if (updates.containsKey("avisManager")) {
                eval.setAvisManager((String) updates.get("avisManager"));
            }
            
            // Mettre à jour la date du rapport si fourni
            if (updates.containsKey("dateRapport")) {
                eval.setDateRapport(new Date());
            }
            
            Evaluation updated = evaluationRepository.save(eval);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Évaluation mise à jour");
            response.put("id", updated.getId());
            response.put("statut", updated.getStatut());
            response.put("avisManager", updated.getAvisManager());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new HashMap<String, String>() {{
                put("erreur", "Statut invalide: " + e.getMessage());
            }});
        } catch (Exception e) {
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
}
```

## 2. Vérifier/Créer Enum - StatutEvaluation.java

```java
public enum StatutEvaluation {
    EN_ATTENTE,                // RH a envoyé au Manager
    EN_ATTENTE_GENERATION,     // Manager a envoyé au RH
    RAPPORT_GENERE,            // Rapport généré
    TERMINE,                   // Évaluation terminée
    ENVOYE_MANAGER
}
```

## 3. Vérifier/Créer Entité - Evaluation.java

**IMPORTANT**: Ajouter ces colonnes/attributs à ton entité existante:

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
    
    // AJOUTER CES 2 COLONNES
    @Column(name = "avis_manager", length = 2000, nullable = true)
    private String avisManager;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_rapport", nullable = true)
    private Date dateRapport;
    // FIN COLONNES À AJOUTER
    
    @Column(name = "questions_json", columnDefinition = "LONGTEXT")
    private String questionsJson;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", length = 50)
    private StatutEvaluation statut;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_creation")
    private Date dateCreation;
    
    // AJOUTER CES GETTERS/SETTERS
    public String getAvisManager() { 
        return avisManager; 
    }
    public void setAvisManager(String avisManager) { 
        this.avisManager = avisManager; 
    }
    
    public Date getDateRapport() { 
        return dateRapport; 
    }
    public void setDateRapport(Date dateRapport) { 
        this.dateRapport = dateRapport; 
    }
    // FIN GETTERS/SETTERS À AJOUTER
    
    // Autres getters/setters existants...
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
    
    public String getQuestionsJson() { return questionsJson; }
    public void setQuestionsJson(String questionsJson) { this.questionsJson = questionsJson; }
    
    public StatutEvaluation getStatut() { return statut; }
    public void setStatut(StatutEvaluation statut) { this.statut = statut; }
    
    public Date getDateCreation() { return dateCreation; }
    public void setDateCreation(Date dateCreation) { this.dateCreation = dateCreation; }
}
```

## 4. Migration BD - Ajouter les colonnes

Exécute cet SQL dans ta base de données:

```sql
-- Si les colonnes n'existent pas, les ajouter
ALTER TABLE evaluations ADD COLUMN IF NOT EXISTS avis_manager VARCHAR(2000) NULL;
ALTER TABLE evaluations ADD COLUMN IF NOT EXISTS date_rapport TIMESTAMP NULL;
ALTER TABLE evaluations ADD COLUMN IF NOT EXISTS statut VARCHAR(50) DEFAULT 'TERMINE';

-- SI TON BD UTILISE UN AUTRE DIALECTE:

-- MySQL:
ALTER TABLE evaluations ADD avis_manager VARCHAR(2000) NULL DEFAULT NULL;
ALTER TABLE evaluations ADD date_rapport TIMESTAMP NULL DEFAULT NULL;

-- PostgreSQL:
ALTER TABLE evaluations ADD COLUMN IF NOT EXISTS avis_manager VARCHAR(2000);
ALTER TABLE evaluations ADD COLUMN IF NOT EXISTS date_rapport TIMESTAMP;

-- SQL Server:
IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'evaluations' AND COLUMN_NAME = 'avis_manager')
    ALTER TABLE evaluations ADD avis_manager VARCHAR(2000) NULL;
IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'evaluations' AND COLUMN_NAME = 'date_rapport')
    ALTER TABLE evaluations ADD date_rapport DATETIME NULL;
```

## 5. Vérifier Repository - EvaluationRepository.java

```java
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
}
```

## Endpoints Disponibles Après Implémentation

| Endpoint | Méthode | Ce que le Frontend envoie |
|----------|---------|--------------------------|
| `/api/evaluations/toutes` | GET | (rien) |
| `/api/evaluations/sauvegarder` | POST | Nouvelle évaluation |
| `/api/evaluations/{id}` | GET | (rien) |
| `/api/evaluations/{id}` | PUT | Mise à jour (statut, avis) |

## Comment ça fonctionne maintenant

### 1 RH Crée Évaluation
```
Frontend POST: /api/evaluations/sauvegarder
Backend: Crée une évaluation avec statut = TERMINE
```

### 2 RH Envoie au Manager
```
Frontend PUT: /api/evaluations/{id}
    Body: { statut: 'EN_ATTENTE', managerId: 2 }
Backend: Met à jour le statut à EN_ATTENTE
```

### 3 Manager Commente et Envoie au RH
```
Frontend PUT: /api/evaluations/{id}
    Body: { avisManager: 'Bon candidat', statut: 'EN_ATTENTE_GENERATION' }
Backend: Sauvegarde l'avis et change le statut
```

### 4 RH Valide la Génération
```
Frontend PUT: /api/evaluations/{id}
    Body: { statut: 'RAPPORT_GENERE', dateRapport: new Date() }
Backend: Met à jour le statut à RAPPORT_GENERE
```

## Tester avec CURL

```bash
# 1. Créer une évaluation
curl -X POST http://localhost:8080/api/evaluations/sauvegarder \
  -H "Content-Type: application/json" \
  -d '{
    "nomEmploye": "Jean Dupont",
    "poste": "Développeur",
    "score": 85,
    "verdict": "Compétent",
    "commentaire": "Bon candidat",
    "questionsJson": "[]"
  }'

# Réponse: {"id": 1, "nomEmploye": "Jean Dupont", ...}

# 2. Envoyer au manager (utiliser l'ID retourné, ex: 1)
curl -X PUT http://localhost:8080/api/evaluations/1 \
  -H "Content-Type: application/json" \
  -d '{
    "statut": "EN_ATTENTE",
    "managerId": "2"
  }'

# 3. Manager ajoute son avis
curl -X PUT http://localhost:8080/api/evaluations/1 \
  -H "Content-Type: application/json" \
  -d '{
    "avisManager": "Excellent candidat, à recruter",
    "statut": "EN_ATTENTE_GENERATION"
  }'

# 4. RH génère le rapport
curl -X PUT http://localhost:8080/api/evaluations/1 \
  -H "Content-Type: application/json" \
  -d '{
    "statut": "RAPPORT_GENERE",
    "dateRapport": true
  }'

# 5. Récupérer toutes les évaluations
curl -X GET http://localhost:8080/api/evaluations/toutes
```

## 📝 Résumé des Changements

✅ **À AJOUTER au Controller:**
- Method PUT `/api/evaluations/{id}` 

✅ **À AJOUTER à l'Entité Evaluation:**
- Colonne `avis_manager` (String, 2000 chars)
- Colonne `date_rapport` (Date)
- Getters/Setters

✅ **À AJOUTER à la BD:**
- ALTER TABLE evaluations ADD avis_manager...
- ALTER TABLE evaluations ADD date_rapport...

✅ **À VÉRIFIER:**
- EvaluationRepository existe
- StatutEvaluation enum avec EN_ATTENTE_GENERATION

## 🚀 Après Implémentation

Une fois cela fait, le frontend fonctionnera complètement:
- Envoyer au manager
- Manager commente et envoie au RH
- RH génère rapport
- RH télécharge/partage rapport

**Redémarre ton serveur Spring Boot après les changements !**
