# Endpoint Manquant: POST /api/cv/upload

## Problème
Le frontend appelle `http://localhost:8080/api/cv/upload` mais cet endpoint n'existe pas dans le backend → **Network Error**

## Solution

### 1. Créer une nouvelle classe de contrôleur

**Crée : `CvUploadController.java`** dans ton package controllers

```java
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@RestController
@RequestMapping("/api/cv")
@CrossOrigin(origins = "*")
public class CvUploadController {

    /**
     * POST /api/cv/upload
     * 
     * Reçoit: fichier PDF + nom + poste
     * Retourne: Liste de questions MCQ basées sur le poste
     * 
     * Le fichier PDF n'est pas analysé (pas d'Apache Tika),
     * mais les questions sont générées selon le poste.
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadCv(
            @RequestParam("fichier") MultipartFile fichier,
            @RequestParam("nom") String nom,
            @RequestParam("poste") String poste) {
        
        try {
            // Valider le fichier
            if (fichier.isEmpty()) {
                return ResponseEntity.badRequest().body("Fichier vide");
            }
            
            if (!fichier.getOriginalFilename().endsWith(".pdf")) {
                return ResponseEntity.badRequest().body("Seuls les PDF sont acceptés");
            }
            
            // Générer les questions selon le poste
            List<Map<String, Object>> questions = genererQuestions(poste);
            
            // Retourner la réponse attendue par le frontend
            Map<String, Object> response = new HashMap<>();
            response.put("competences", questions);
            response.put("message", "Questions générées avec succès");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                new HashMap<String, String>() {{
                    put("erreur", "Erreur traitement CV: " + e.getMessage());
                }}
            );
        }
    }

   
    private List<Map<String, Object>> genererQuestions(String poste) {
        List<Map<String, Object>> questions = new ArrayList<>();
        
        String posteNorm = poste.toLowerCase();
        
        // Questions par type de poste
        if (posteNorm.contains("java") || posteNorm.contains("développeur")) {
            questions.addAll(questionsJava());
        }
        if (posteNorm.contains("python") || posteNorm.contains("data")) {
            questions.addAll(questionsPython());
        }
        if (posteNorm.contains("sql") || posteNorm.contains("base") || posteNorm.contains("données")) {
            questions.addAll(questionsSql());
        }
        if (posteNorm.contains("react") || posteNorm.contains("frontend")) {
            questions.addAll(questionsReact());
        }
        
        // Si aucune spécialité détectée, questions génériques
        if (questions.isEmpty()) {
            questions.addAll(questionsGeneriques());
        }
        
        return questions;
    }

    // ========= SÉRIES DE QUESTIONS PAR SPÉCIALITÉ =========

    private List<Map<String, Object>> questionsJava() {
        List<Map<String, Object>> q = new ArrayList<>();
        
        q.add(creerQuestion(
            "Java",
            "Qu'est-ce qu'une classe abstraite en Java?",
            new String[]{"Une classe impossible à instancier", "Une classe normale", "Une classe finale", "Un type de données"},
            "Une classe impossible à instancier"
        ));
        
        q.add(creerQuestion(
            "Java",
            "Quelle est la différence entre == et .equals() ?",
            new String[]{"== compare les références, .equals() compare les valeurs", "C'est la même chose", ".equals() est plus rapide", "Il n'existe pas de différence"},
            "== compare les références, .equals() compare les valeurs"
        ));
        
        q.add(creerQuestion(
            "Java",
            "Qu'est-ce que le garbage collection?",
            new String[]{"Mécanisme automatique de libération mémoire", "Un problème de performance", "Une fonction à appeler manuellement", "Une classe de la JDK"},
            "Mécanisme automatique de libération mémoire"
        ));
        
        q.add(creerQuestion(
            "Java",
            "Qu'est-ce que l'héritage en POO?",
            new String[]{"Transmission de propriétés d'une classe parent à une classe enfant", "Une variable statique", "Une interface", "Un package"},
            "Transmission de propriétés d'une classe parent à une classe enfant"
        ));
        
        q.add(creerQuestion(
            "Java",
            "Et les exceptions - try/catch ou throws?",
            new String[]{"try/catch pour gérer l'exception localement, throws pour la déléguer", "try/catch et throws font la même chose", "throws est obsolète", "Les exceptions ne doivent jamais être gérées"},
            "try/catch pour gérer l'exception localement, throws pour la déléguer"
        ));
        
        return q;
    }

    private List<Map<String, Object>> questionsPython() {
        List<Map<String, Object>> q = new ArrayList<>();
        
        q.add(creerQuestion(
            "Python",
            "Qu'est-ce qu'une liste en Python?",
            new String[]{"Un tableau dynamique ordonné et mutable", "Un ensemble", "Un dictionnaire", "Un tuple immuable"},
            "Un tableau dynamique ordonné et mutable"
        ));
        
        q.add(creerQuestion(
            "Python",
            "Qu'est-ce qu'une list comprehension?",
            new String[]{"Syntaxe compacte pour créer listes: [x*2 for x in range(5)]", "Une boucle for", "Une condition if", "Un commentaire"},
            "Syntaxe compacte pour créer listes: [x*2 for x in range(5)]"
        ));
        
        q.add(creerQuestion(
            "Python",
            "Quelle est la différence entre append() et extend()?",
            new String[]{"append() ajoute un élément, extend() ajoute une liste entière", "C'est la même chose", "extend() est plus rapide", "append() pour listes, extend() pour tuples"},
            "append() ajoute un élément, extend() ajoute une liste entière"
        ));
        
        return q;
    }

    private List<Map<String, Object>> questionsSql() {
        List<Map<String, Object>> q = new ArrayList<>();
        
        q.add(creerQuestion(
            "SQL",
            "Qu'est-ce qu'une clé primaire?",
            new String[]{"Colonne unique qui identifie chaque enregistrement", "Une colonne de texte", "Une colonne numérique", "Un index"},
            "Colonne unique qui identifie chaque enregistrement"
        ));
        
        q.add(creerQuestion(
            "SQL",
            "Diff JOIN, LEFT JOIN, INNER JOIN?",
            new String[]{"LEFT JOIN: all gauche + match droit | INNER JOIN: matches seulement", "C'est la même chose", "JOIN est plus rapide", "Il n'existe que le INNER JOIN"},
            "LEFT JOIN: all gauche + match droit | INNER JOIN: matches seulement"
        ));
        
        q.add(creerQuestion(
            "SQL",
            "Qu'est-ce qu'une transaction?",
            new String[]{"Ensemble d'opérations qui doit réussir entièrement ou échouer", "Une requête SELECT", "Un index", "Un trigger"},
            "Ensemble d'opérations qui doit réussir entièrement ou échouer"
        ));
        
        return q;
    }

    private List<Map<String, Object>> questionsReact() {
        List<Map<String, Object>> q = new ArrayList<>();
        
        q.add(creerQuestion(
            "React",
            "Qu'est-ce qu'un Hook React?",
            new String[]{"Fonction pour utiliser state/effet dans composants fonctionnels", "Une classe", "Un middleware", "Un type de import"},
            "Fonction pour utiliser state/effet dans composants fonctionnels"
        ));
        
        q.add(creerQuestion(
            "React",
            "Diff entre state et props?",
            new String[]{"state: données internes, props: données reçues du parent", "C'est la même chose", "props est plus rapide", "state ne peut pas changer"},
            "state: données internes, props: données reçues du parent"
        ));
        
        q.add(creerQuestion(
            "React",
            "À quoi sert useEffect()?",
            new String[]{"Exécuter du code après le rendu (appels API, timers...)", "Créer du state", "Créer des props", "Un type de className"},
            "Exécuter du code après le rendu (appels API, timers...)"
        ));
        
        return q;
    }

    private List<Map<String, Object>> questionsGeneriques() {
        List<Map<String, Object>> q = new ArrayList<>();
        
        q.add(creerQuestion(
            "Général",
            "Qu'est-ce qu'une API REST?",
            new String[]{"Service web utilisant HTTP pour CRUD via endpoints", "Une base de données", "Un langage de prog", "Un serveur"},
            "Service web utilisant HTTP pour CRUD via endpoints"
        ));
        
        q.add(creerQuestion(
            "Général",
            "Qu'est-ce que le versioning?",
            new String[]{"Gestion de l'historique + versions du code (git)", "Un type de base de données", "Un navigateur", "Une librairie"},
            "Gestion de l'historique + versions du code (git)"
        ));
        
        q.add(creerQuestion(
            "Général",
            "Qu'est-ce qu'un algorithme?",
            new String[]{"Suite de pas pour résoudre un problème", "Un programme", "Une variable", "Une fonction"},
            "Suite de pas pour résoudre un problème"
        ));
        
        return q;
    }

    /**
     * Helper: crée une question au format expected par le frontend
     */
    private Map<String, Object> creerQuestion(String categorie, String texte, String[] choix, String bonneReponse) {
        Map<String, Object> q = new HashMap<>();
        q.put("categorie", categorie);
        q.put("texte", texte);
        q.put("choix", choix);
        q.put("bonne_reponse", bonneReponse);
        return q;
    }
}
```

---

## 2. Configuration (déjà là, vérifiée!)

Dans `application.properties` ou `application.yml`:

```properties
# Upload files
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

---

## 3. Tester

1. **Redémarre ton backend** (si déjà rédeployé)
2. Lance le frontend: `npm start`
3. Remplis le formulaire d'évaluation
4. Upload un PDF (n'importe lequel, pas parsé)
5. **Les questions devraient s'afficher** ✅

---

## Format de réponse attendu par le frontend

```json
{
  "competences": [
    {
      "categorie": "Java",
      "texte": "Qu'est-ce qu'une classe abstraite?",
      "choix": ["A", "B", "C", "D"],
      "bonne_reponse": "A"
    },
    
  ]
}
```

**Ton frontend le reçoit ligne 196 et** `setQuestions(data.competences)` → affiche le QCM ✅

---
