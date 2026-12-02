# 🎯 Workflow Complet - Génération de Rapport PDF

## 📊 Vue d'ensemble du flux

```
RH Créé Éval → Envoie au Manager → Manager Commente → Envoie au RH → 
RH Confirme → Rapport Généré → Consulte/Télécharge/Partage
```

## ⏸️ Étape 1: RH crée & envoie Évaluation au Manager

**Component:** `Evaluation.js` (ÉTAPE RÉSULTAT)

1. RH remplit le formulaire (nom, poste, CV)
2. RH passe le test à l'employé
3. RH voit le résultat du test avec:
   - Score en pourcentage
   - Verdict (Compétent / Partiellement / Insuffisant)
   - Détail des questions (bonnes/mauvaises réponses)

4. **ROH ENVOIE AU MANAGER** en cliquant sur "Envoyer au manager →"
   - Sélectionne un manager
   - **Status** → `EN_ATTENTE`

```javascript
async function envoyerAuManager() {
  await axios.post(
    'http://localhost:8080/api/evaluations/' + evaluationId + '/envoyer-manager',
    { 
      managerId: managerChoisi,
      statut: 'EN_ATTENTE'
    }
  );
}
```

## 👔 Étape 2: Manager Reçoit et Commente

**Component:** `DashboardManager.js`

1. Manager voit les évaluations en attente (`statut = EN_ATTENTE`)
2. Manager clique sur "Donner mon avis →"
3. Manager voit:
   - Score et verdict de l'évaluation
   - Détail du test
   - Champ pour écrire son commentaire

4. **MANAGER VALIDE & ENVOIE AU RH** en cliquant "Valider et envoyer au RH (génération rapport)"
   - Envoie son commentaire
   - **Status** → `EN_ATTENTE_GENERATION`

```javascript
async function envoyerAvis() {
  await axios.post(
    'http://localhost:8080/api/evaluations/' + selected.id + '/envoyer-rh',
    { 
      avisManager: commentaire,
      statut: 'EN_ATTENTE_GENERATION'
    }
  );
}
```

**Backend (/api/evaluations/{id}/envoyer-rh):**
```java
@PostMapping("/{id}/envoyer-rh")
public ResponseEntity<?> envoyerAuRH(@PathVariable Long id, @RequestBody EnvoyerRHRequest request) {
    Evaluation eval = evaluationRepository.findById(id).orElseThrow();
    eval.setAvisManager(request.getAvisManager());
    eval.setStatut(StatutEvaluation.EN_ATTENTE_GENERATION);
    evaluationRepository.save(eval);
    return ResponseEntity.ok("Envoyé au RH");
}
```

## 🆗 Étape 3: RH Valide la Génération

**Component:** `DashboardRH.js` → Onglet "⏳ Attente validation"

1. RH voit les évaluations en attente de validation (`statut = EN_ATTENTE_GENERATION`)
2. Pour chaque évaluation:
   - 👤 Nom et poste de l'employé
   - 📊 Score du test
   - 💬 Avis du manager
   - 📋 Bouton "Valider et générer le rapport"

3. **RH CONFIRME LA GÉNÉRATION**
   - Clique "Valider et générer le rapport"
   - Modal de confirmation apparaît
   - RH confirme → Rapport généré

```javascript
async function validerEtGenerer(evaluationId) {
  await axios.post(
    `http://localhost:8080/api/rapports/${evaluationId}/valider-generer`,
    {}
  );
}
```

**Backend (/api/rapports/{evaluationId}/valider-generer):**
```java
@PostMapping("/{evaluationId}/valider-generer")
public ResponseEntity<?> validerEtGenerer(@PathVariable Long evaluationId) {
    Evaluation eval = evaluationRepository.findById(evaluationId).orElseThrow();
    eval.setStatut(StatutEvaluation.RAPPORT_GENERE);
    eval.setDateRapport(new Date());
    evaluationRepository.save(eval);
    return ResponseEntity.ok("Rapport généré");
}
```

## 📄 Étape 4: RH Consulte/Télécharge/Partage

**Component:** `DashboardRH.js` → Onglet "📄 Rapports"

1. RH voit tous les rapports générés (`statut = RAPPORT_GENERE`)
2. Pour chaque rapport affichage:
   - 👤 Nom et poste
   - 📊 Score du test
   - 🎯 Verdict et commentaire de l'évaluation
   - 💬 Avis du manager
   - 📅 Date de génération

3. **RH PEUT:**

### A. Télécharger le PDF
```javascript
async function telechargerRapport(evaluationId, nomEmploye) {
  const response = await axios.get(
    `http://localhost:8080/api/rapports/${evaluationId}/pdf`,
    { responseType: 'blob' }
  );
  // Déclenche téléchargement: Rapport_[NOM]_[DATE].pdf
}
```

**Backend (GET /api/rapports/{evaluationId}/pdf):**
- Génère PDF avec iText7 contenant:
  - Infos employé
  - Score et verdict
  - Commentaire évaluation
  - Avis manager
- Retourne le blob PDF

### B. Partager par email
```javascript
async function partagerRapport(evaluationId) {
  const email = window.prompt('Email du destinataire:');
  await axios.post(
    `http://localhost:8080/api/rapports/${evaluationId}/partager`,
    { email }
  );
}
```

**Backend (POST /api/rapports/{evaluationId}/partager):**
```java
@PostMapping("/{evaluationId}/partager")
public ResponseEntity<?> partagerRapport(
    @PathVariable Long evaluationId,
    @RequestBody PartageRequest request) {
    
    Evaluation eval = evaluationRepository.findById(evaluationId).orElseThrow();
    byte[] pdfContent = rapportService.genererRapportPdf(evaluationId);
    
    // Envoyer email avec le PDF
    emailService.envoyerRapport(request.getEmail(), eval.getNomEmploye(), pdfContent);
    
    return ResponseEntity.ok("Rapport partagé");
}
```

## 🗄️ Statuts Utilisation

```
EN_ATTENTE              → RH a envoyé au Manager
EN_ATTENTE_GENERATION   → Manager a envoyé au RH, pas encore généré
RAPPORT_GENERE          → Rapport généré, visible/téléchargeable
TERMINE                 → Évaluation terminée
```

## 📋 Endpoints Backend Requis

| Endpoint | Méthode | Description |
|----------|---------|-------------|
| `/api/evaluations/{id}/envoyer-manager` | POST | RH envoie au Manager (statut EN_ATTENTE) |
| `/api/evaluations/{id}/envoyer-rh` | POST | Manager envoie au RH (avis + EN_ATTENTE_GENERATION) |
| `/api/rapports/{id}/valider-generer` | POST | RH valide la génération (statut RAPPORT_GENERE) |
| `/api/rapports/{id}/pdf` | GET | Télécharger le PDF |
| `/api/rapports/{id}/partager` | POST | Partager par email |

## 🔐 Contrôle d'Accès

- **RH seulement:**
  - Créer évaluation
  - Voir "Attente validation"
  - Voir "Rapports"
  - Télécharger PDF
  - Partager rapport

- **Manager seulement:**
  - Voir évaluations en attente
  - Ajouter commentaire
  - Envoyer au RH

- **Personne ayant reçu le rapport:**
  - Consulter le rapport partagé (selon implémentation)

## 💾 Données Sauvegardées

```java
@Entity
public class Evaluation {
    // Existantes
    Long id
    String nomEmploye
    String poste
    Integer score
    String verdict
    String commentaire           // Commentaire initial de l'évaluation
    String questionsJson
    
    // Nouvelles
    String avisManager           // Commentaire du manager
    Date dateRapport             // Date de génération du rapport
    StatutEvaluation statut      // EN_ATTENTE, EN_ATTENTE_GENERATION, RAPPORT_GENERE
}
```

## 📝 Classes Request/Response Requis

```java
public class EnvoyerManagerRequest {
    private String managerId;
    private String statut;
}

public class EnvoyerRHRequest {
    private String avisManager;
    private String statut;
}

public class PartageRequest {
    private String email;
}
```

## 🧪 Scénario de Test Complet

1. **RH**: Créer évaluation → "Envoyer au Manager"
2. **Manager**: Reçoit → "Donner mon avis" → "Valider et envoyer au RH"
3. **RH**: Voir dans "⏳ Attente validation" → "Valider et générer le rapport"
4. **RH**: Voir dans "📄 Rapports" → "📥 Télécharger PDF"
5. **RH**: "📧 Partager" → Entrer email → Rapport envoyé

## 📊 Contenu PDF Généré

```
╔═══════════════════════════════════╗
║  📄 RAPPORT D'ÉVALUATION          ║
╚═══════════════════════════════════╝

👤 INFORMATIONS DE L'EMPLOYÉ
───────────────────────────
Nom : [NOM]
Poste : [POSTE]

🎯 RÉSULTATS DU TEST
────────────────────
Score obtenu : [SCORE]%
Verdict : [VERDICT]

📝 ÉVALUATION
─────────────
[COMMENTAIRE INITIAL]

💬 AVIS DU MANAGER
──────────────────
[AVIS MANAGER]

───────────────────────────────────
Rapport généré le : [DATE ET HEURE]
```

## 🎨 UI/UX - Onglets et Boutons

### Navbar RH
```
📋 Évaluation | 📊 Consultations | ⏳ Attente validation | 📄 Rapports | 📈 Productivité | ⚙️ Paramètres
```

### Onglet "Attente validation"
- Liste des évaluations avec `EN_ATTENTE_GENERATION`
- Affiche avis manager
- Bouton "📋 Valider et générer le rapport" (convertit en RAPPORT_GENERE)

### Onglet "Rapports"
- Liste des rapports avec `RAPPORT_GENERE`
- Bouton "📥 Télécharger PDF"
- Bouton "📧 Partager"

## ✅ Checklist Implémentation Backend

- [ ] Ajouter enum `EN_ATTENTE_GENERATION` à StatutEvaluation
- [ ] Ajouter colonnes `avis_manager` et `date_rapport` à table `evaluations`
- [ ] Créer endpoint POST `/api/evaluations/{id}/envoyer-manager`
- [ ] Créer endpoint POST `/api/evaluations/{id}/envoyer-rh`
- [ ] Créer endpoint POST `/api/rapports/{id}/valider-generer`
- [ ] Créer endpoint GET `/api/rapports/{id}/pdf` (génération PDF)
- [ ] Créer endpoint POST `/api/rapports/{id}/partager` (envoi email)
- [ ] Créer classes Request/Response
- [ ] Configurer service email (optionnel pour partage)
- [ ] Tester flux complet
