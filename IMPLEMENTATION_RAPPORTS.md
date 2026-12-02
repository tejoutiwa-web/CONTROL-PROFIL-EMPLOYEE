# 📄 Implémentation - Génération de Rapports après Commentaires Manager

## 🎯 Objectif
Générer automatiquement un rapport téléchargeable en PDF visible uniquement au RH après qu'un manager commente une évaluation.

## ✅ Implémentation Frontend (React) - COMPLÈTE

### 1. **Navbar.js** - Menu Rapports ajouté
```jsx
const MENUS_RH = [
  { label: '📋 Évaluation', page: 'evaluation' },
  { label: '📊 Consultations', page: 'consultations' },
  { label: '📄 Rapports', page: 'rapports' },  // ✨ NOUVEAU
  { label: '📈 Productivité', page: 'productivite' },
  { label: '⚙️ Paramètres', page: 'parametres' },
];
```

### 2. **DashboardRH.js** - Composant Rapports créé
- Nouvel onglet "📄 Rapports" dans le menu du RH
- Affichage de tous les rapports générés après commentaires manager
- Chaque rapport affiche :
  - 👤 Nom de l'employé et poste
  - 📊 Score du test + badge de couleur
  - 🎯 Verdict de l'évaluation et commentaire initial
  - 💬 Commentaire du manager (surlignage spécial)
  - **📥 Bouton "Télécharger PDF"** 
  - 📅 Date de génération du rapport

### 3. **Bouton de Téléchargement PDF** 
```javascript
async function telechargerRapport(evaluationId, nomEmploye) {
  setTelechargeant(evaluationId);
  try {
    const response = await axios.get(
      `http://localhost:8080/api/rapports/${evaluationId}/pdf`,
      { responseType: 'blob' }
    );
    
    // Créer un blob et déclencher le téléchargement
    const url = window.URL.createObjectURL(new Blob([response.data]));
    const lien = document.createElement('a');
    lien.href = url;
    lien.setAttribute('download', 
      `Rapport_${nomEmploye.replace(/\s+/g, '_')}_${new Date().toISOString().split('T')[0]}.pdf`
    );
    document.body.appendChild(lien);
    lien.click();
    lien.parentNode.removeChild(lien);
  } catch (e) {
    alert('Erreur lors du téléchargement du rapport');
  }
  setTelechargeant(null);
}
```

### 4. **DashboardManager.js** - Génération rapport au commentaire
```javascript
async function envoyerAvis() {
  if (!commentaire) { alert('Entrez un commentaire'); return; }
  try {
    await axios.post(`http://localhost:8080/api/evaluations/${selected.id}/avis`, 
      { commentaire });
    
    // Générer le rapport (nouveau endpoint requis)
    await axios.post('http://localhost:8080/api/rapports/generer', {
      evaluationId: selected.id,
      commentaireManager: commentaire
    });
    
    setEnvoye(true);
    charger();
  }
}
```

### 5. **DashboardRH.js** - Compteur statistiques mis à jour
- Ajouté compteur "Rapports" dans la barre d'en-tête
- Compte les évaluations avec statut RAPPORT_GENERE

## ⚠️ Implémentation Backend (Java EE) - À FAIRE



### Résumé des étapes backend :

1. **Ajouter dépendance iText7** dans `pom.xml`
   ```xml
   <dependency>
       <groupId>com.itextpdf</groupId>
       <artifactId>itext7-core</artifactId>
       <version>7.2.5</version>
   </dependency>
   ```

2. **Mettre à jour entité Evaluation**
   - Ajouter colonne `avis_manager` (String, 2000 chars)
   - Ajouter colonne `date_rapport` (Timestamp)
   - Ajouter enum `StatutEvaluation` avec valeur `RAPPORT_GENERE`

3. **Créer RapportService**
   - Génère un PDF contenant :
     - ✏️ Informations employé (nom, poste)
     - 📊 Résultats du test (score, verdict)
     - 📝 Commentaire de l'évaluation initiale
     - 💬 Commentaire du manager
     - 📅 Date de génération

4. **Créer RapportController**
   - Endpoint `GET /api/rapports/{evaluationId}/pdf`
   - Retourne le fichier PDF en blob

5. **Mettre à jour endpoint `/api/evaluations/{id}/avis`**
   - Accepte le commentaire du manager
   - Stocke dans `avis_manager`
   - Met à jour statut à `RAPPORT_GENERE`
   - Met à jour `dateRapport`

## 🔄 Workflow Complet

```
1. RH crée une évaluation → Status: EN_ATTENTE
2. Manager reçoit l'évaluation
3. Manager donne son avis (commentaire)
   ↓
4. Frontend appelle POST /api/evaluations/{id}/avis
   ↓
5. Backend met à jour:
   - avis_manager = commentaire du manager
   - statut = RAPPORT_GENERE
   - dateRapport = maintenant
   ↓
6. RH voit le rapport dans l'onglet "📄 Rapports"
7. RH clique sur "📥 Télécharger PDF"
   ↓
8. Frontend appelle GET /api/rapports/{id}/pdf
   ↓
9. Backend génère PDF avec iText7:
   - Titre: "RAPPORT D'ÉVALUATION"
   - Infos employé
   - Résultats du test
   - Verdict + Commentaire évaluation
   - Avis du manager
   - Date de génération
   ↓
10. PDF est téléchargé par l'utilisateur
```

## 📊 Contenu du rapport PDF

Le PDF généré contient :

```
╔════════════════════════════════════════════╗
║     📄 RAPPORT D'ÉVALUATION                ║
╚════════════════════════════════════════════╝

👤 INFORMATIONS DE L'EMPLOYÉ
───────────────────────────
Nom : [NOM_EMPLOYE]
Poste : [POSTE]

🎯 RÉSULTATS DU TEST
────────────────────
Score obtenu : [SCORE]%
Verdict : [VERDICT]
Évaluation : [COMMENTAIRE_EVAL]

💬 AVIS DU MANAGER
──────────────────
[AVIS_MANAGER]

───────────────────────────────────────────────
Rapport généré le : [DATE]
```

## 🧪 Test Complet

1. Se connecter en tant que RH
2. Créer une évaluation
3. Se connecter en tant que Manager
4. Envoyer un commentaire sur l'évaluation
5. ✅ Voir le rapport dans l'onglet "📄 Rapports"
6. ✅ Cliquer sur "📥 Télécharger PDF"
7. ✅ Vérifier que le PDF est téléchargé avec toutes les infos

## 📝 Notes Importantes

- Le rapport ne peut être téléchargé que s'il a un commentaire du manager
- Le PDF est généré à la volée (pas de stockage fichier)
- Le nom du fichier est formaté : `Rapport_[NOM]_[DATE].pdf`
- Seuls les RH peuvent voir et télécharger les rapports
